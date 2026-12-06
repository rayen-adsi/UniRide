package tn.fss.uniride.soap.exception;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlType;

/**
 * Détail d'une erreur SOAP. Il apparaît dans la balise <detail> de la SOAP Fault,
 * ce qui permet au client de connaître le code précis de l'erreur.
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "faultInfo", propOrder = {"code", "message"})
public class FaultInfo {
    private String code;
    private String message;

    public FaultInfo() { }
    public FaultInfo(String code, String message) { this.code = code; this.message = message; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
