package tn.fss.uniride.soap.exception;

import jakarta.xml.ws.WebFault;

/**
 * Exception métier transformée par JAX-WS en <b>SOAP Fault</b>.
 * Le pattern "faultBean" (getFaultInfo) place un objet FaultInfo dans la balise &lt;detail&gt;.
 */
@WebFault(name = "EtudiantInconnuFault")
public class EtudiantInconnuException extends Exception {

    private final FaultInfo faultInfo;

    public EtudiantInconnuException(String message) {
        this(message, new FaultInfo("ETUDIANT_INCONNU", message));
    }

    public EtudiantInconnuException(String message, FaultInfo faultInfo) {
        super(message);
        this.faultInfo = faultInfo;
    }

    public FaultInfo getFaultInfo() {
        return faultInfo;
    }
}
