package model;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.persistence.*;

@Entity
@Table(name = "contas")
public class Conta implements Serializable {
	

	/*
	 * 
Sugestões de Ideias de Projetos

Se procura um tema para desenvolver e praticar toda a arquitetura em conjunto, considere estas opções:
 1. Sistema de E-Commerce com Processamento de Pedidos, Encomendas, registo de entregas, registo de envios, 
 	Gestão de stocks existente. Em JSF, PrimeFaces, EJB, JMS, JAX-RS, SOAP ,JAXB, JTA, JPA, Hibernate, MySQL5 ,
 	WildFly 20 , JEE 8, tratamento de exceptions, Relatórios de encomendas, relatorios de entregas, 
 	relatórios de stock existente, Relatório de faturação CRUD de utilizadores, funcionarios, Produtos, 
 	encomendas, envios, Stoks, Admin, envio de e-mail Menu para gestão da aplicação.
 	Gerar todas as Entidades JPA e ManagedBeans JSF e páginas .xhtml para os CRUDs completos (Produtos, Encomendas, Stocks).
 	E todas as associações de tabelas relacionadas. Script para criar Tabelas e Insert de dados nas tabelas
	 	 
	O utilizador finaliza a compra numa interface PrimeFaces, 
	um EJB grava o pedido no MySQL via Hibernate e envia uma mensagem JMS para uma fila que processa a faturação
	e o envio de e-mails em segundo plano.

2. Portal de Gestão Bancária ou Transferências. 
	Em JSF, PrimeFaces, EJB, JMS, JAX-RS, SOAP ,JAXB, JTA, JPA, Hibernate, MySQL5 , WildFly 20 , JEE 8, tratamento de exceptions,
	A interface regista transferências entre contas, 
	enquanto um Message-Driven Bean (JMS) consome a fila de transações 
	para validar fraudes e atualizar os saldos de forma assíncrona.
	CRUD completo de Gestão Bancária ou Transferências incluido Gerar relatorios PDF,
	Gestão de utilizadores, funcionarios e adminstrador do banco
	
3. Sistema de Agendamento e Notificações Hospitalares. 
	Em JSF, PrimeFaces, EJB, JMS, JAX-RS, SOAP ,JAXB, JTA, JPA, Hibernate, MySQL5 , WildFly 20 , JEE 8, tratamento de exceptions,
	Permite marcar consultas numa agenda visual (PrimeFaces p:schedule), 
	persistindo os dados no MySQL e disparando alertas assíncronos via JMS
	para os médicos e pacientes, sistema de Login para Médicos e Enfermeiros, Gerar Relatório PDF da Consulta
	,Gerar PDF ficha do pacientes.
	
4 . Projecto completo Sistema de Gestão de Formação (Cursos e Alunos), 
	Em PrimeFace, JSF, Maven, JEE6 , JDK8, GlassFish 4, MySQL 5, Web Services JAX-RS RESTful e JAX-WS SOAP, JAX-WS/JAXB, JMS, JTA, JPA, Hibertente,
	com CRUD completo de Alunos, Cursos, , gerar, produzir e consumir o XML e JSON script para criar tabelas 
	e insert dados nas tabelas as tabelas tem de ter campos listas e campos LOCALDATE 
	gerar relacionamento entre tabelas gerar testes para SOAPUI e POSTMAN, INSOMNIA	
	 * 
	 * */

	private static final long serialVersionUID = -322564954683244723L;

	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String numeroConta;

    @Column(nullable = false)
    private String titular;

    @Column(nullable = false)
    private BigDecimal saldo;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getNumeroConta() {
		return numeroConta;
	}

	public void setNumeroConta(String numeroConta) {
		this.numeroConta = numeroConta;
	}

	public String getTitular() {
		return titular;
	}

	public void setTitular(String titular) {
		this.titular = titular;
	}

	public BigDecimal getSaldo() {
		return saldo;
	}

	public void setSaldo(BigDecimal saldo) {
		this.saldo = saldo;
	}

    // Getters e Setters omitidos por brevidade
    
}
