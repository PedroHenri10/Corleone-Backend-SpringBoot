package com.corleone.exceptionhandler;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorEnum {

    ERRO_GENERICO(
            HttpStatus.INTERNAL_SERVER_ERROR,
            1000,
            "Erro interno do sistema"
    ),

    REQUEST_INVALIDO(
            HttpStatus.BAD_REQUEST,
            1001,
            "Dados inválidos"
    ),

    RECURSO_NAO_ENCONTRADO(
            HttpStatus.NOT_FOUND,
            1002,
            "Recurso não encontrado"
    ),

    REGRA_NEGOCIO(
            HttpStatus.BAD_REQUEST,
            1003,
            "Regra de negócio violada"
    ),
    NAO_AUTENTICADO(
            HttpStatus.UNAUTHORIZED,
            1004,
            "Autenticação necessária"
    ),
    ACESSO_NEGADO(
            HttpStatus.FORBIDDEN,
            1005,
            "Acesso negado"
    ),

    USUARIO_NAO_ENCONTRADO(
            HttpStatus.NOT_FOUND,
            2001,
            "Usuário não encontrado"
    ),

    CARGO_NAO_ENCONTRADO(
            HttpStatus.NOT_FOUND,
            2002,
            "Cargo não encontrado"
    ),
    CREDENCIAIS_INVALIDAS(
            HttpStatus.UNAUTHORIZED,
            2003,
            "Credenciais inválidas"
    ),
    CPF_INVALIDO(
            HttpStatus.BAD_REQUEST,
            2006,
            "O CPF informado é inválido"
    ),
    CPF_JA_CADASTRADO(HttpStatus.CONFLICT,
            2004,
            "O CPF informado já está cadastrado"
    ),
    EMAIL_JA_CADASTRADO(
            HttpStatus.CONFLICT,
            2005,
            "O e-mail informado já está cadastrado"
    ),
    EMAIL_INVALIDO(
            HttpStatus.BAD_REQUEST,
            2007,
            "O e-mail informado é inválido"
    ),
    CARGO_INATIVO(
            HttpStatus.UNPROCESSABLE_CONTENT,
            2008,
            "O cargo informado está inativo"
    ),
    FUNCIONARIO_NAO_ENCONTRADO(
            HttpStatus.NOT_FOUND,
            2009,
            "Funcionário não encontrado"
    ),
    ENDERECO_NAO_ENCONTRADO(
            HttpStatus.NOT_FOUND,
            2010,
            "Endereço não encontrado"
    ), FUNCIONARIO_INATIVO(
            HttpStatus.UNPROCESSABLE_CONTENT,
            2011,
            "Funcionário está inativo"
    ),
    CARGO_JA_CADASTRADO(
            HttpStatus.CONFLICT,
            2012,
            "Cargo já cadastrado no sistema"
    ),
    LOGIN_JA_CADASTRADO(
            HttpStatus.CONFLICT,
            2013,
            "Login já cadastrado no sistema"
    ),
    ROLE_NAO_ENCONTRADA(
            HttpStatus.NOT_FOUND,
            2014,
            "Uma ou mais Roles não foram encontradas no sistema"
    ),
    USUARIO_INATIVO(
            HttpStatus.UNPROCESSABLE_CONTENT,
            2015,
            "Usuário já inativo"
    ),
    FORNECEDOR_NAO_ENCONTRADO(
            HttpStatus.NOT_FOUND,
            2016,
            "Fornecedor não encontrado"
    ),
    CNPJ_JA_CADASTRADO(HttpStatus.CONFLICT,
            2017,
            "O CNPJ informado já está cadastrado"
    ),
    FORNECEDOR_INATIVO(
            HttpStatus.UNPROCESSABLE_CONTENT,
            2018,
            "Fornecedor já inativo"
    ),
    CATEGORIA_NAO_ENCONTRADA(
            HttpStatus.NOT_FOUND,
            2019,
            "Categoria não encontrada"
    ),

    CATEGORIA_JA_CADASTRADA(
            HttpStatus.BAD_REQUEST,
            2020,
            "Já existe uma categoria com esse nome"
    ),
    CATEGORIA_INATIVO(
            HttpStatus.UNPROCESSABLE_CONTENT,
            2021,
            "A categoria informada já está inativa"
    ),
    CLIENTE_NAO_ENCONTRADO(
            HttpStatus.NOT_FOUND,
            2022,
            "Cliente não encontrado"
    ),
    CLIENTE_INATIVO(
            HttpStatus.UNPROCESSABLE_CONTENT,
            2023,
            "O cliente informado já está inativo"
    ),
    SABOR_NAO_ENCONTRADO(
            HttpStatus.NOT_FOUND,
            2024,
            "Sabor não encontrado"
    ),

    SABOR_JA_CADASTRADO(
            HttpStatus.UNPROCESSABLE_CONTENT,
            2025,
            "Já existe um sabor com esse nome"
    ),

    SABOR_INATIVO(
            HttpStatus.UNPROCESSABLE_CONTENT,
            2026,
            "O sabor informado já está inativo"
    ),
    TAMANHO_NAO_ENCONTRADO(
            HttpStatus.NOT_FOUND,
            2027,
            "Tamanho não encontrado"
    ),

    TAMANHO_JA_CADASTRADO(
            HttpStatus.CONFLICT,
            2028,
            "Já existe um tamanho cadastrado com esse nome"
    ),

    TAMANHO_INATIVO(
            HttpStatus.UNPROCESSABLE_CONTENT,
            2029,
            "O tamanho informado já está inativo"
    ),
    BORDA_NAO_ENCONTRADA(
            HttpStatus.NOT_FOUND,
            2030,
            "Borda não encontrada"
    ),

    BORDA_JA_CADASTRADA(
            HttpStatus.CONFLICT,
            2031,
            "Já existe uma borda cadastrada com esse nome"
    ),

    BORDA_INATIVA(
            HttpStatus.BAD_REQUEST,
            2032,
            "A borda informada já está inativa"
    ),
    PRODUTO_NAO_ENCONTRADO(
            HttpStatus.NOT_FOUND,
            2033,
            "Produto não encontrado"
    ),

    PRODUTO_JA_CADASTRADO(
            HttpStatus.CONFLICT,
            2034,
            "Já existe um produto cadastrado com esse código"
    ),
    PRODUTO_INATIVO(
            HttpStatus.UNPROCESSABLE_CONTENT,
            2035,
            "O produto informado já está inativo"
    ),
    INGREDIENTE_NAO_ENCONTRADO(
            HttpStatus.NOT_FOUND,
            2036,
            "Ingrediente não encontrado"
    ),
    INGREDIENTE_INATIVO(
            HttpStatus.UNPROCESSABLE_CONTENT,
            2037,
            "Ingrediente informado Inativo"
    ),
    INGREDIENTE_JA_CADASTRADO(
            HttpStatus.CONFLICT,
            2038,
            "Já existe um ingrediente cadastrado com esse nome"
    ),
    ESTOQUE_INSUFICIENTE(
            HttpStatus.BAD_REQUEST,
            2039,
            "Quantidade insuficiente em estoque"
    ),
    ESTOQUE_NAO_ENCONTRADO(
            HttpStatus.NOT_FOUND,
            2040,
            "Estoque não encontrado."
    ),
    ESTOQUE_INGREDIENTE_INSUFICIENTE(
            HttpStatus.BAD_REQUEST,
            2041,
            "Quantidade ingrediente insuficiente em estoque"
    ),
    MOVIMENTO_INGREDIENTE_NAO_ENCONTRADO(
            HttpStatus.NOT_FOUND,
            2042,
            "Movimento de estoque não encontrado."
    ),
    ENTREGA_NAO_ENCONTRADA(
            HttpStatus.NOT_FOUND,
            2043,
            "Entrega não encontrada"
    ),

    PEDIDO_JA_POSSUI_ENTREGA(
            HttpStatus.CONFLICT,
            2044,
            "O pedido já possui uma entrega cadastrada"
    ),
    PEDIDO_NAO_ENCONTRADO(
            HttpStatus.NOT_FOUND,
            2045,
            "Pedido não encontrado"
    ),
    MESA_NAO_ENCONTRADA(
            HttpStatus.NOT_FOUND,
            2046,
            "Mesa não encontrada"
    ),
    MESA_JA_CADASTRADA(
            HttpStatus.CONFLICT,
            2047,
            "Já existe uma mesa com esse número."
    ),
    MESA_INATIVA(
            HttpStatus.UNPROCESSABLE_CONTENT,
            2048,
            "A operação não pode ser realizada porque a mesa está inativa."
    ),
    MESA_NAO_DISPONIVEL(
            HttpStatus.UNPROCESSABLE_CONTENT,
            2049,
            "A mesa não está livre para a operação solicitada."
    ),
    MESA_NAO_OCUPADA(
            HttpStatus.UNPROCESSABLE_CONTENT,
            2050,
            "Não é possível fechar uma mesa que não está ocupada."
    ),
    MESA_NAO_RESERVADA(
            HttpStatus.UNPROCESSABLE_CONTENT,
            2051,
            "Não é possível cancelar ou utilizar uma reserva inexistente."
    ),
    AVALIACAO_NAO_ENCONTRADA(
            HttpStatus.NOT_FOUND,
            2052,
            "Avaliação não encontrada."
    ),

    NOTA_INVALIDA(
            HttpStatus.BAD_REQUEST,
            2053,
            "A nota da avaliação deve estar entre 1 e 5."
    ),

    PEDIDO_JA_AVALIADO(
            HttpStatus.CONFLICT,
            2054,
            "Este pedido já possui uma avaliação."
    ),
    CUPOM_NAO_ENCONTRADO(
            HttpStatus.NOT_FOUND,
            2055,
            "Cupom não encontrado."
    ),

    CUPOM_JA_CADASTRADO(
            HttpStatus.CONFLICT,
            2056,
            "Já existe um cupom cadastrado com esse código."
    ),

    PERIODO_CUPOM_INVALIDO(
            HttpStatus.UNPROCESSABLE_CONTENT,
            2057,
            "A data final do cupom não pode ser anterior à data inicial."
    ),

    VALOR_MINIMO_CUPOM_INVALIDO(
            HttpStatus.UNPROCESSABLE_CONTENT,
            2058,
            "O valor mínimo do cupom deve ser maior que zero."
    ),

    CUPOM_INATIVO(
            HttpStatus.UNPROCESSABLE_CONTENT,
            2059,
            "Não é possível utilizar um cupom inativo."
    ),
    CONFIGURACAO_NAO_ENCONTRADA(
            HttpStatus.NOT_FOUND,
            2060,
            "Configuração não encontrada."
    ),

    CONFIGURACAO_JA_CADASTRADA(
            HttpStatus.CONFLICT,
            2061,
            "Já existe uma configuração cadastrada com essa chave."
    ),
    PROMOCAO_NAO_ENCONTRADA(
            HttpStatus.NOT_FOUND,
            2062,
            "Promoção não encontrada."
    ),
    PRODUTO_JA_EM_PROMOCAO(
            HttpStatus.CONFLICT,
            2063,
            "O produto já possui uma promoção cadastrada."
    ),

    PERCENTUAL_PROMOCAO_INVALIDO(
            HttpStatus.UNPROCESSABLE_CONTENT,
            2064,
            "O percentual da promoção deve estar entre 0 e 100."
    ),
    PERIODO_PROMOCAO_INVALIDO(
            HttpStatus.UNPROCESSABLE_CONTENT,
            2065,
            "O período da promoção é inválido."
    ),
    PROMOCAO_INATIVA(
            HttpStatus.UNPROCESSABLE_CONTENT,
            2066,
            "A promoção está inativa."
    ),
    PROMOCAO_FORA_DA_VIGENCIA(
            HttpStatus.UNPROCESSABLE_CONTENT,
            2067,
            "A promoção não está vigente."
    ),
    PAGAMENTO_NAO_ENCONTRADO(
            HttpStatus.NOT_FOUND,
            2068,
            "Forma de pagamento não encontrada."
    ),

    PAGAMENTO_JA_CADASTRADO(
            HttpStatus.CONFLICT,
            2069,
            "Forma de pagamento já cadastrada."
    ),

    PAGAMENTO_INATIVO(
            HttpStatus.UNPROCESSABLE_CONTENT,
            2070,
            "A forma de pagamento está inativa."
    ),
    CAIXA_NAO_ENCONTRADO(
            HttpStatus.NOT_FOUND,
            2071,
            "Caixa não encontrado."
    ),

    CAIXA_JA_ABERTO(
            HttpStatus.CONFLICT,
            2072,
            "Já existe um caixa aberto."
    ),

    CAIXA_NAO_ABERTO(
            HttpStatus.UNPROCESSABLE_CONTENT,
            2073,
            "O caixa não está aberto."
    ),

    CAIXA_JA_FECHADO(
            HttpStatus.UNPROCESSABLE_CONTENT,
            2074,
            "O caixa já está fechado."
    ),

    VALOR_ABERTURA_INVALIDO(
            HttpStatus.UNPROCESSABLE_CONTENT,
            2075,
            "O valor de abertura deve ser maior ou igual a zero."
    ),

    VALOR_FECHAMENTO_INVALIDO(
            HttpStatus.UNPROCESSABLE_CONTENT,
            2076,
            "O valor de fechamento deve ser maior ou igual a zero."
    ),
    LANCAMENTO_CAIXA_NAO_ENCONTRADO(
            HttpStatus.NOT_FOUND,
            2077,
            "Lançamento de caixa não encontrado."
    ),

    LANCAMENTO_CAIXA_INVALIDO(
            HttpStatus.UNPROCESSABLE_CONTENT,
            2078,
            "Lançamento de caixa inválido."
    ),

    CAIXA_LANCAMENTO_NAO_PERMITIDO(
            HttpStatus.UNPROCESSABLE_CONTENT,
            2079,
            "Não é possível realizar lançamentos em um caixa fechado."
    ),
    PEDIDO_NAO_EDITAVEL(
            HttpStatus.UNPROCESSABLE_CONTENT,
            2080,
            "O pedido não pode mais ser editado."
    ),

    PEDIDO_NAO_CANCELAVEL(
            HttpStatus.UNPROCESSABLE_CONTENT,
            2081,
            "O pedido não pode ser cancelado."
    ),

    PEDIDO_NAO_FINALIZAVEL(
            HttpStatus.UNPROCESSABLE_CONTENT,
            2082,
            "O pedido não pode ser finalizado."
    ),

    ITEM_PEDIDO_NAO_ENCONTRADO(
            HttpStatus.NOT_FOUND,
            2083,
            "Item do pedido não encontrado."
    ),

    ITEM_PEDIDO_INVALIDO(
            HttpStatus.UNPROCESSABLE_CONTENT,
            2084,
            "Item do pedido inválido."
    ),

    QUANTIDADE_ITEM_PEDIDO_INVALIDA(
            HttpStatus.UNPROCESSABLE_CONTENT,
            2085,
            "A quantidade do item do pedido deve ser maior que zero."
    ),

    PEDIDO_BORDA_NAO_ENCONTRADO(
            HttpStatus.NOT_FOUND,
            2086,
            "Borda do pedido não encontrada."
    ),
    STATUS_PEDIDO_INVALIDO(
            HttpStatus.UNPROCESSABLE_CONTENT,
            2087,
            "O status do pedido é obrigatório."
    ),
    ENDERECO_EM_USO(
            HttpStatus.CONFLICT,
            2088,
            "Não é possível excluir o endereço pois ele está vinculado a outro registro."
    ),
    STATUS_ENTREGA_INVALIDO(
            HttpStatus.UNPROCESSABLE_CONTENT,
            2089,
            "Não é possível alterar o status atual da entrega para o status informado."
    ),
    MESA_EM_USO(
            HttpStatus.UNPROCESSABLE_CONTENT,
            2090,
            "Só é possível desativar uma mesa livre."
    ),
    PAGAMENTO_JA_ATIVO(
            HttpStatus.UNPROCESSABLE_CONTENT,
            2091,
            "A forma de pagamento já está ativa."
    ),
    ESTOQUE_QUANTIDADE_INVALIDA(
            HttpStatus.UNPROCESSABLE_CONTENT,
            2092,
            "A quantidade da entrada ou da saída deve ser maior que zero."
    ),
    ROLE_INATIVA(
            HttpStatus.UNPROCESSABLE_CONTENT,
            2093,
            "Uma ou mais roles informadas estão inativas."
    ),
    DASHBOARD_PERIODO_INVALIDO(
            HttpStatus.BAD_REQUEST,
            2094,
            "O período do dashboard é inválido. Informe início e fim com início menor que o fim, no máximo 366 dias."
    ),
    AUDITORIA_NAO_ENCONTRADA(
            HttpStatus.NOT_FOUND,
            2095,
            "Registro de auditoria não encontrado."
    );

    private final HttpStatus httpStatus;
    private final Integer errorCode;
    private final String errorMessage;

    ErrorEnum(
            HttpStatus httpStatus,
            Integer errorCode,
            String errorMessage
    ) {
        this.httpStatus = httpStatus;
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
    }
}
