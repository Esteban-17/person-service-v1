package co.edu.uptc.personservice.controller;

import co.edu.uptc.personservice.dto.PageResponse;
import co.edu.uptc.personservice.dto.PersonDto;
import co.edu.uptc.personservice.dto.PersonRequest;
import co.edu.uptc.personservice.dto.PersonResponse;
import co.edu.uptc.personservice.service.PersonService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/people")
public class PersonController {

    private static final Logger log = LoggerFactory.getLogger(PersonController.class);

    // Tope maximo de elementos por pagina (defensa adicional al de application.properties)
    private static final int MAX_PAGE_SIZE = 100;
    private static final int DEFAULT_PAGE_SIZE = 20;

    private final PersonService service;

    @Value("${app.service-name:UNKNOWN_SERVICE}")
    private String serviceName;

    @Value("${app.pod-name:local-pod}")
    private String podName;

    public PersonController(PersonService service) {
        this.service = service;
    }

    /**
     * GET /people?page=0&size=20&sort=id,asc
     *
     * Paginacion:
     *  - Si el cliente no manda nada, devuelve la primera pagina con 20 elementos.
     *  - Si manda size mayor a MAX_PAGE_SIZE, se recorta. Nunca se devuelve toda la tabla.
     *  - Si manda page o size negativos, responde 400.
     */
    @GetMapping
    public ResponseEntity<PageResponse<PersonDto>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "" + DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = "id,asc") String sort) {

        if (page < 0 || size <= 0) {
            log.warn("[{}] Parametros invalidos en GET /people: page={} size={}",
                    podName, page, size);
            return ResponseEntity.badRequest().build();
        }

        // Recortar tamano si se excede
        int safeSize = Math.min(size, MAX_PAGE_SIZE);
        if (safeSize != size) {
            log.warn("[{}] size={} excede el maximo permitido. Se recorta a {}",
                    podName, size, safeSize);
        }

        Pageable pageable = PageRequest.of(page, safeSize, parseSort(sort));

        log.info("[{}] GET /people page={} size={} sort={}",
                podName, page, safeSize, sort);

        Page<PersonDto> result = service.getAll(pageable);

        log.info("[{}] GET /people respondio {} elementos (total={})",
                podName, result.getNumberOfElements(), result.getTotalElements());

        return ResponseEntity.ok(PageResponse.from(result, serviceName, podName));
    }

    @PostMapping
    public ResponseEntity<PersonResponse> save(@Valid @RequestBody PersonRequest request) {
        log.info("[{}] POST /people name={} lastName={} age={}",
                podName, request.getName(), request.getLastName(), request.getAge());

        PersonResponse response = service.save(request);

        log.info("[{}] POST /people creado id={}", podName, response.getId());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/whoami")
    public String whoami(HttpServletRequest request) {
        String ip = request.getLocalAddr();
        int port = request.getLocalPort();
        String message = "Responde " + serviceName + " (pod=" + podName + ") desde IP "
                + ip + " puerto " + port;
        log.info("[{}] GET /people/whoami -> {}", podName, message);
        return message;
    }

    /**
     * Convierte un parametro tipo "campo,direccion" en un Sort.
     * Ej: "id,asc"  -> Sort.by("id").ascending()
     *     "name,desc" -> Sort.by("name").descending()
     */
    private Sort parseSort(String sortParam) {
        try {
            String[] parts = sortParam.split(",");
            String property = parts[0].trim();
            Sort.Direction direction = parts.length > 1
                    ? Sort.Direction.fromString(parts[1].trim())
                    : Sort.Direction.ASC;
            return Sort.by(direction, property);
        } catch (Exception ex) {
            log.warn("[{}] sort invalido '{}', usando id,asc por defecto", podName, sortParam);
            return Sort.by(Sort.Direction.ASC, "id");
        }
    }
}
