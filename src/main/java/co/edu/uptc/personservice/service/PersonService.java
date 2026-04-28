package co.edu.uptc.personservice.service;

import co.edu.uptc.personservice.dto.PersonDto;
import co.edu.uptc.personservice.dto.PersonRequest;
import co.edu.uptc.personservice.dto.PersonResponse;
import co.edu.uptc.personservice.model.Person;
import co.edu.uptc.personservice.persistence.PersonRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class PersonService {

    private static final Logger log = LoggerFactory.getLogger(PersonService.class);

    private final PersonRepository repository;

    @Value("${app.service-name:UNKNOWN_SERVICE}")
    private String serviceName;

    @Value("${app.pod-name:local-pod}")
    private String podName;

    public PersonService(PersonRepository repository) {
        this.repository = repository;
    }

    /**
     * Devuelve una pagina de Person como PersonDto.
     * Repository.findAll(Pageable) ya hace el LIMIT/OFFSET en SQL,
     * por lo que NO carga toda la tabla en memoria.
     */
    public Page<PersonDto> getAll(Pageable pageable) {
        log.debug("[{}] Consultando page={} size={}",
                podName, pageable.getPageNumber(), pageable.getPageSize());

        Page<Person> page = repository.findAll(pageable);

        return page.map(p -> {
            PersonDto dto = new PersonDto();
            dto.setId(p.getId());
            dto.setName(p.getName());
            dto.setLastName(p.getLastName());
            dto.setAge(p.getAge());
            return dto;
        });
    }

    public PersonResponse save(PersonRequest request) {
        Person person = new Person(
                request.getName(),
                request.getLastName(),
                request.getAge()
        );

        Person savedPerson = repository.save(person);

        log.debug("[{}] Persona persistida id={}", podName, savedPerson.getId());

        PersonResponse response = new PersonResponse();
        response.setId(savedPerson.getId());
        response.setName(savedPerson.getName());
        response.setLastName(savedPerson.getLastName());
        response.setAge(savedPerson.getAge());
        response.setMessage("Persona Registrada (" + serviceName + " / pod=" + podName + ")");
        return response;
    }
}
