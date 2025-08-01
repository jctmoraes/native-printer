package com.jean.plugins.printer;

import com.getcapacitor.Logger;

public class NativePrinter {

    public String echo(String value) {
        Logger.info("Echo", value);
        return value;
    }
}
