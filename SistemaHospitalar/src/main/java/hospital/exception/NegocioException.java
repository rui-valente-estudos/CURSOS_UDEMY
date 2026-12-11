package hospital.exception;

import javax.ejb.ApplicationException;

@ApplicationException(rollback = true)
public class NegocioException extends Exception {
    private static final long serialVersionUID = -7761544239443986228L;

	public NegocioException(String message) {
        super(message);
    }
}