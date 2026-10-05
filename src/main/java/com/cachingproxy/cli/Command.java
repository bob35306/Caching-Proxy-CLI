package com.cachingproxy.cli;

/**
 * Command pattern interface for CLI actions.
 */
public interface Command {
    void execute() throws Exception;
}
