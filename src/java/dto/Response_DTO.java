
package dto;

import com.google.gson.annotations.Expose;
import java.io.Serializable;


public class Response_DTO implements Serializable{

    /**
     * @return the Message
     */

    
    @Expose
    private boolean success;
    
    @Expose
    private Object content;
    
    @Expose
    private String message;
    
    public Response_DTO(){}
    
    public Response_DTO(boolean success, Object content){
        this.success = success;
        this.content = content;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public Object getContent() {
        return content;
    }

    public void setContent(Object content) {
        this.content = content;
    }

    public void setMessage(String message) {
        this.message = message;
    }
        public String getMessage() {
        return message;
    }
}
