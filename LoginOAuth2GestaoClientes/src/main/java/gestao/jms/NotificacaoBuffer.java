package gestao.jms;

import javax.enterprise.context.ApplicationScoped;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@ApplicationScoped
public class NotificacaoBuffer {
    private final List<String> mensagens = Collections.synchronizedList(new ArrayList<>());

    public void adicionar(String msg) {
        mensagens.add(0, msg);
        if (mensagens.size() > 10) {
            mensagens.remove(mensagens.size() - 1);
        }
    }

    public List<String> getMensagens() {
        return new ArrayList<>(mensagens);
    }
}
