package Assignment_one;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Assignment_one.Document class representing documents uploaded by volunteers
 * @author Aaditya kumar Jaiswal
 * @studentID e2300549
 */
public class Document implements Serializable {
    private static final long serialVersionUID = 4L;

    private String docType;
    private LocalDate expiryDate;
    private String imageFile;

    /**
     * Constructor for Assignment_one.Document
     * @param docType the document type (PASSPORT, CERTIFICATE, VISA)
     * @param expiryDate the expiry date (null if not applicable)
     * @param imageFile the image file name
     */
    public Document(String docType, LocalDate expiryDate, String imageFile) {
        this.docType = docType;
        this.expiryDate = expiryDate;
        this.imageFile = imageFile;
    }

    /** @return document type */
    public String getDocType() { return docType; }

    /** @param docType the document type */
    public void setDocType(String docType) { this.docType = docType; }

    /** @return expiry date */
    public LocalDate getExpiryDate() { return expiryDate; }

    /** @param expiryDate the expiry date */
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }

    /** @return image file name */
    public String getImageFile() { return imageFile; }

    /** @param imageFile the image file name */
    public void setImageFile(String imageFile) { this.imageFile = imageFile; }

    @Override
    public String toString() {
        String expiry = (expiryDate != null) ? expiryDate.toString() : "N/A";
        return docType + " | Expiry: " + expiry + " | File: " + imageFile;
    }
}
