package com.corleone.endereco.validator;

import com.corleone.cliente.repository.ClienteRepository;
import com.corleone.endereco.entity.Endereco;
import com.corleone.endereco.repository.EnderecoRepository;
import com.corleone.entrega.repository.EntregaRepository;
import com.corleone.exception.BusinessException;
import com.corleone.exception.ResourceNotFoundException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.fornecedor.repository.FornecedorRepository;
import com.corleone.funcionario.repository.FuncionarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EnderecoValidator {

    private final EnderecoRepository enderecoRepository;
    private final ClienteRepository clienteRepository;
    private final FuncionarioRepository funcionarioRepository;
    private final FornecedorRepository fornecedorRepository;
    private final EntregaRepository entregaRepository;

    public Endereco validarEndereco(Integer id) {
        return enderecoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorEnum.ENDERECO_NAO_ENCONTRADO));
    }

    public void validarEnderecoSemVinculo(Integer enderecoId) {
        if (clienteRepository.existsByEnderecoId(enderecoId)
                || funcionarioRepository.existsByEndereco_Id(enderecoId)
                || fornecedorRepository.existsByEndereco_Id(enderecoId)
                || entregaRepository.existsByEndereco_Id(enderecoId)) {
            throw new BusinessException(ErrorEnum.ENDERECO_EM_USO);
        }
    }
}
