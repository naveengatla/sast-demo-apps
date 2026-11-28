package demo.controller;

import java.io.ByteArrayInputStream;
import java.io.ObjectInputStream;
import org.springframework.web.bind.annotation.*;

/** Insecure deserialization. */
@RestController
public class ImportController {

    public record Order(String item, int quantity) {}

    @PostMapping("/import")
    public String importRaw(@RequestBody byte[] body) throws Exception {
        // ruleid: java-spring-deser-objectinputstream
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(body))) {
            return String.valueOf(in.readObject());
        }
    }

    @PostMapping("/import-safe")
    public String importSafe(@RequestBody Order order) {
        // ok: java-spring-deser-objectinputstream
        return order.item() + " x" + order.quantity();
    }
}
