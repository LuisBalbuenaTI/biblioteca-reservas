package com.mitocode.controller;

import com.mitocode.dto.ClientDTO;
import com.mitocode.model.Client;
import com.mitocode.service.IClientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.mvc.WebMvcLinkBuilder;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/v1/clients")
@RequiredArgsConstructor
public class ClientController {

    private final IClientService service;
    private final ModelMapper defaultMapper;

    @GetMapping
    public ResponseEntity<List<ClientDTO>> findAll() throws Exception {
        List<ClientDTO> list = service.findAll().stream().map(this::convertToDto).toList();

        return ResponseEntity.ok(list);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClientDTO> findById(@PathVariable Integer id) throws Exception {
        Client client = service.findById(id);

        return ResponseEntity.ok(this.convertToDto(client));
    }

    @PostMapping
    public ResponseEntity<Void> save(@Valid @RequestBody ClientDTO dto) throws Exception {
        Client obj = service.save(this.convertToEntity(dto));

        //localhost:8080/v1/clients/4
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(obj.getIdClient()).toUri();

        return ResponseEntity.created(location).build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClientDTO> update(@PathVariable Integer id, @Valid @RequestBody ClientDTO dto) throws Exception {
        Client obj = service.update(id, this.convertToEntity(dto));

        return ResponseEntity.ok(this.convertToDto(obj));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) throws Exception {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/hateoas/{id}")
    public EntityModel<ClientDTO> findByIdHateoas(@PathVariable Integer id) throws Exception {
        ClientDTO dto = this.convertToDto(service.findById(id));

        EntityModel<ClientDTO> entityModel = EntityModel.of(dto);
        //localhost:8080/v1/clients/1
        WebMvcLinkBuilder link1 = linkTo(methodOn(ClientController.class).findById(id));
        WebMvcLinkBuilder link2 = linkTo(methodOn(ClientController.class).findAll());
        WebMvcLinkBuilder link3 = linkTo(methodOn(LanguageController.class).changeLanguage("ES"));

        entityModel.add(link1.withRel("client-self-info"));
        entityModel.add(link2.withRel("all-clients"));
        entityModel.add(link3.withRel("change-language-ES"));

        return entityModel;
    }

    @GetMapping("/pageable")
    public ResponseEntity<Page<ClientDTO>> listPageable(Pageable pageable) throws Exception {
        Page<ClientDTO> page = service.listPage(pageable).map(this::convertToDto);
        return ResponseEntity.ok(page);
    }

    private Client convertToEntity(ClientDTO dto) {
        return defaultMapper.map(dto, Client.class);
    }

    private ClientDTO convertToDto(Client client) {
        return defaultMapper.map(client, ClientDTO.class);
    }
}
