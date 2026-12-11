package pt.ecommerce.exception;

import javax.ejb.ApplicationException;

@ApplicationException(rollback = true)
public class NegocioException extends Exception {
	
    private static final long serialVersionUID = -5205336321774225314L;

	public NegocioException(String message) {
        super(message);
    }
}
