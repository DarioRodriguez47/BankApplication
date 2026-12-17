package com.devsu.hackerearth.backend.client.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.devsu.hackerearth.backend.client.model.dto.ClientDto;
import com.devsu.hackerearth.backend.client.model.dto.PartialClientDto;
import com.devsu.hackerearth.backend.client.repository.ClientRepository;

import java.util.stream.Collectors;

import org.springframework.transaction.annotation.Transactional;
import com.devsu.hackerearth.backend.client.exception.BusinessException;
import com.devsu.hackerearth.backend.client.exception.ResourceNotFoundException;
import com.devsu.hackerearth.backend.client.mapper.ClientMapper;
import com.devsu.hackerearth.backend.client.model.Client;


@Service
public class ClientServiceImpl implements ClientService {

	private final ClientRepository clientRepository;

	public ClientServiceImpl(ClientRepository clientRepository) {
		this.clientRepository = clientRepository;
	}

	@Override
	@Transactional(readOnly = true)
	public List<ClientDto> getAll() {
		return clientRepository.findAll().stream()
			.map(ClientMapper::toDto)
			.collect(Collectors.toList());
	}

	@Override
		@Transactional(readOnly = true)
	public ClientDto getById(Long id) {
		return ClientMapper.toDto(findClient(id));
	}


	@Override
	@Transactional
	public ClientDto create(ClientDto clientDto) {
		validate(clientDto);
		Client client = ClientMapper.toEntity(clientDto);
		return ClientMapper.toDto(clientRepository.save(client));
	}

	@Override
	@Transactional
	public ClientDto update(ClientDto clientDto) {
		validate(clientDto);
		Client client = findClient(clientDto.getId());
		ClientMapper.updateEntity(client, clientDto);
		return ClientMapper.toDto(clientRepository.save(client));
	}

	@Override
	@Transactional
   public ClientDto partialUpdate(Long id, PartialClientDto partialClientDto) {

			Client client = findClient(id);
			client.setActive(partialClientDto.isActive());
			return ClientMapper.toDto(clientRepository.save(client));
		}

	@Override
	@Transactional
	public void deleteById(Long id) {
		if (!clientRepository.existsById(id)){
			throw new ResourceNotFoundException("Client not found with id: " + id);
		}
		clientRepository.deleteById(id);
	}

	private Client findClient(Long id){
		return clientRepository.findById(id).
			orElseThrow(() -> new ResourceNotFoundException("Client not found with id" + id));
	}

	private void validate(ClientDto clientDto){

		if (clientDto.getAge() < 0){
			throw new BusinessException("Age cannot be negative");
		}
	}
}
