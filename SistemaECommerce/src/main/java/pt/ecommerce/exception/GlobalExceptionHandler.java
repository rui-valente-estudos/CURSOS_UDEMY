package pt.ecommerce.exception;

import javax.faces.FacesException;
import javax.faces.application.FacesMessage;
import javax.faces.application.NavigationHandler;
import javax.faces.application.ViewExpiredException;
import javax.faces.context.ExceptionHandler;
import javax.faces.context.ExceptionHandlerWrapper;
import javax.faces.context.FacesContext;
import javax.faces.event.ExceptionQueuedEvent;
import javax.faces.event.ExceptionQueuedEventContext;
import java.util.Iterator;

public class GlobalExceptionHandler extends ExceptionHandlerWrapper {

    public GlobalExceptionHandler(ExceptionHandler wrapped) {
        super(wrapped);
    }

    @Override
    public void handle() throws FacesException {
        Iterator<ExceptionQueuedEvent> iterator = getUnhandledExceptionQueuedEvents().iterator();

        while (iterator.hasNext()) {
            ExceptionQueuedEvent event = iterator.next();
            ExceptionQueuedEventContext context = (ExceptionQueuedEventContext) event.getSource();
            Throwable throwable = context.getException();

            FacesContext fc = FacesContext.getCurrentInstance();
            if (fc == null) {
                iterator.remove();
                continue;
            }

            try {
                // Se a sessão/view expirou, redireciona limpo para o login
                if (throwable instanceof ViewExpiredException) {
                    NavigationHandler nav = fc.getApplication().getNavigationHandler();
                    nav.handleNavigation(fc, null, "pretty:login");
                    fc.renderResponse();
                } else {
                    Throwable causaRaiz = obterCausaRaiz(throwable);
                    fc.addMessage(null, new FacesMessage(
                            FacesMessage.SEVERITY_ERROR,
                            "Erro na Operação",
                            causaRaiz.getMessage() != null ? causaRaiz.getMessage() : "Ocorreu um erro inesperado."
                    ));
                }
            } finally {
                // Deve ser chamado EXATAMENTE UMA VEZ por iteração
                iterator.remove();
            }
        }

        getWrapped().handle();
    }

    private Throwable obterCausaRaiz(Throwable t) {
        Throwable cause = t;
        while (cause.getCause() != null && cause.getCause() != cause) {
            cause = cause.getCause();
        }
        return cause;
    }
}
