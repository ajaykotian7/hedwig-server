package dev.ajaykotian.hedwig.error;

/**
 * Base class for "X doesn't exist". Every subclass becomes a 404.
 */
public abstract class NotFoundException extends RuntimeException {

    protected NotFoundException(String message) {
        super(message);
    }
}