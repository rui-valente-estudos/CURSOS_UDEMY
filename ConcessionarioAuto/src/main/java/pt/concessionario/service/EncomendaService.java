package pt.concessionario.service;

import org.apache.kafka.clients.producer.*;
import org.apache.kafka.common.serialization.StringSerializer;
import pt.concessionario.model.*;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import javax.annotation.Resource;
import javax.ejb.SessionContext;
import javax.ejb.Stateless;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import javax.jms.JMSContext;
import javax.jms.Queue;
import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Properties;

@Stateless
public class EncomendaService {

    @PersistenceContext(unitName = "CarSalesPU")
    private EntityManager em;

    @Resource
    private SessionContext sessionContext;

    @Inject
    private JMSContext jmsContext;

    @Resource(lookup = "java:/jms/queue/MinhaFila")
    private Queue encomendasQueue;

    private Producer<String, String> kafkaProducer;

    @PostConstruct
    public void init() {
        Properties props = new Properties();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, "192.168.0.8:9092");
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        kafkaProducer = new KafkaProducer<>(props);
    }

    @PreDestroy
    public void cleanup() {
        if (kafkaProducer != null) kafkaProducer.close();
    }

    public List<Carro> listarCarros() {
        return em.createQuery("SELECT c FROM Carro c ORDER BY c.marca, c.modelo", Carro.class).getResultList();
    }

    public List<Cliente> listarClientes() {
        return em.createQuery("SELECT cl FROM Cliente cl ORDER BY cl.nome", Cliente.class).getResultList();
    }

    public List<Encomenda> listarEncomendas() {
    	Utilizador user = getUtilizadorDaSessao();
        if (user.getRole().equals("VENDEDOR")) {
            return em.createQuery("SELECT e FROM Encomenda e WHERE e.vendedor.username = :user ORDER BY e.dataEncomenda DESC", Encomenda.class)
            		.setParameter("user", user.getUsername()).getResultList();
        } else {
            return em.createQuery("SELECT e FROM Encomenda e WHERE e.cliente.utilizador.username = :user ORDER BY e.dataEncomenda DESC", Encomenda.class)
                     .setParameter("user", user.getUsername()).getResultList();
        }
    }

    
    public void guardarCarro(Carro carro) {
        if (carro.getId() == null) em.persist(carro);
        else em.merge(carro);
    }

    
    public void guardarCliente(Cliente cliente) {
        if (cliente.getId() == null) em.persist(cliente);
        else em.merge(cliente);
    }

    
    public void registarEncomenda(Long carroId, Long clienteIdSelecionado) throws Exception {
        Carro carro = em.find(Carro.class, carroId);
        if (carro == null || carro.getStock() <= 0) {
            throw new Exception("Viatura indisponível em stock.");
        }
        Utilizador user = getUtilizadorDaSessao();
        String usernameAutenticado = user.getUsername();
        //String usernameAutenticado = sessionContext.getCallerPrincipal().getName();
        Utilizador utilizadorAtual = em.find(Utilizador.class, usernameAutenticado);
        Cliente clienteFinal;
        Utilizador vendedorResponsavel = null;
        

        //if (sessionContext.isCallerInRole("VENDEDOR")) {
        if(user.getRole().equals("VENDEDOR")) {
            if (clienteIdSelecionado == null) throw new Exception("Selecione um cliente.");
            clienteFinal = em.find(Cliente.class, clienteIdSelecionado);
            vendedorResponsavel = utilizadorAtual;
        } else {
            try {
                clienteFinal = em.createQuery("SELECT c FROM Cliente c WHERE c.utilizador.username = :user", Cliente.class)
                                 .setParameter("user", usernameAutenticado).getSingleResult();
            } catch (NoResultException e) {
                throw new Exception("Ficha de cliente não associada.");
            }
        }

        carro.setStock(carro.getStock() - 1);
        em.merge(carro);

        Encomenda encomenda = new Encomenda();
        encomenda.setCliente(clienteFinal);
        encomenda.setCarro(carro);
        encomenda.setVendedor(vendedorResponsavel);
        encomenda.setValorTotal(carro.getPreco());
        encomenda.setDataEncomenda(LocalDateTime.now());
        encomenda.setEstado(vendedorResponsavel != null ? "CONFIRMADA" : "PENDENTE");
        em.persist(encomenda);
        em.flush();

        String payload = String.format("Encomenda #%d | Cliente: %s | Viatura: %s %s | Valor: %s €",
                encomenda.getId(), clienteFinal.getNome(), carro.getMarca(), carro.getModelo(), encomenda.getValorTotal());

        jmsContext.createProducer().send(encomendasQueue, payload);
        kafkaProducer.send(new ProducerRecord<>("vendas-carros", String.valueOf(encomenda.getId()), payload));
    }

    
    public List<Encomenda> gerarRelatorioVendas(LocalDateTime inicio, LocalDateTime fim, String estado) {
        StringBuilder jpql = new StringBuilder("SELECT e FROM Encomenda e WHERE 1=1 ");
        if (inicio != null) jpql.append("AND e.dataEncomenda >= :inicio ");
        if (fim != null) jpql.append("AND e.dataEncomenda <= :fim ");
        if (estado != null && !estado.isEmpty() && !"TODOS".equals(estado)) jpql.append("AND e.estado = :estado ");
        jpql.append("ORDER BY e.dataEncomenda DESC");

        TypedQuery<Encomenda> query = em.createQuery(jpql.toString(), Encomenda.class);
        if (inicio != null) query.setParameter("inicio", inicio);
        if (fim != null) query.setParameter("fim", fim);
        if (estado != null && !estado.isEmpty() && !"TODOS".equals(estado)) query.setParameter("estado", estado);
        return query.getResultList();
    }

    
    public List<Object[]> obterVendasPorMarca() {
        return em.createQuery("SELECT e.carro.marca, SUM(e.valorTotal) FROM Encomenda e WHERE e.estado <> 'CANCELADA' GROUP BY e.carro.marca", Object[].class)
                 .getResultList();
    }

   
    public List<Object[]> obterVendasPorVendedor() {
        return em.createQuery("SELECT COALESCE(e.vendedor.username, 'Online (Cliente)'), COUNT(e) FROM Encomenda e WHERE e.estado <> 'CANCELADA' GROUP BY e.vendedor.username", Object[].class)
                 .getResultList();
    }
    
    public Utilizador getUtilizadorDaSessao() {
        return (Utilizador) FacesContext.getCurrentInstance()
                                        .getExternalContext()
                                        .getSessionMap()
                                        .get("utilizadorLogado");
    }
    
    
}
