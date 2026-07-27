package gympie.springboot.mmm.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String resource, Object id) {
        super(resource + " with identifier '" + id + "' was not found.");
    }
}
