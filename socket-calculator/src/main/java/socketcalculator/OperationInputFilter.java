package socketcalculator;

import java.io.ObjectInputFilter;

final class OperationInputFilter {
    static final ObjectInputFilter INSTANCE = ObjectInputFilter.Config.createFilter(
            "maxdepth=4;maxrefs=16;maxbytes=1024;maxarray=0;"
                    + "socketcalculator.Operation;"
                    + "socketcalculator.Operation$OperationType;"
                    + "java.lang.Enum;!*"
    );

    private OperationInputFilter() {
    }
}
