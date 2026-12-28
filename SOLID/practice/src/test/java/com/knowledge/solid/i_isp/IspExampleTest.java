package com.knowledge.solid.i_isp;

import com.knowledge.solid.i_isp.bad.BadBasicPrinter;
import com.knowledge.solid.i_isp.bad.BadMultiFunctionDevice;
import com.knowledge.solid.i_isp.good.BasicPrinter;
import com.knowledge.solid.i_isp.good.OfficeAllInOneMachine;
import com.knowledge.solid.i_isp.good.Printer;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class IspExampleTest {

    @Test
    void badBasicPrinterThrowsForUnsupportedMethodsForcedByFatInterface() {
        BadMultiFunctionDevice device = new BadBasicPrinter();
        assertEquals("Printing: Contract.pdf", device.print("Contract.pdf"));
        assertThrows(UnsupportedOperationException.class, () -> device.scan("Contract.pdf"));
        assertThrows(UnsupportedOperationException.class, () -> device.fax("Contract.pdf"));
    }

    @Test
    void goodSegregatedInterfacesLetEachDeviceImplementOnlyWhatItSupports() {
        BasicPrinter basicPrinter = new BasicPrinter();
        OfficeAllInOneMachine officeMachine = new OfficeAllInOneMachine();

        List<Printer> allPrinters = List.of(basicPrinter, officeMachine);
        assertEquals("Printing: Report.pdf", allPrinters.get(0).print("Report.pdf"));
        assertEquals("Office printing: Report.pdf", allPrinters.get(1).print("Report.pdf"));

        assertEquals("Office scanning: Report.pdf", officeMachine.scan("Report.pdf"));
        assertEquals("Office faxing: Report.pdf", officeMachine.fax("Report.pdf"));
    }
}
