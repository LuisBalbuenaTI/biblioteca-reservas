package com.mitocode.service;

import com.mitocode.model.Client;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IClientService extends ICRUD<Client, Integer> {

    Page<Client> listPage(Pageable pageable);

}
