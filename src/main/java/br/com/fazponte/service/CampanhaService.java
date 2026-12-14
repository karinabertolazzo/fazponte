package br.com.fazponte.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import br.com.fazponte.dto.CampanhaCadastroDTO;
import br.com.fazponte.dto.AtividadeVoluntariaCadastroDTO;
import br.com.fazponte.dto.ProgramacaoCampanhaCadastroDTO;
import br.com.fazponte.dto.CartinhaCadastroDTO;

import br.com.fazponte.entity.Campanha;
import br.com.fazponte.entity.Ong;
import br.com.fazponte.entity.Usuario;
import br.com.fazponte.entity.AtividadeVoluntaria;
import br.com.fazponte.entity.ProgramacaoCampanha;
import br.com.fazponte.entity.Cartinha;

import br.com.fazponte.enums.StatusCampanha;
import br.com.fazponte.enums.TipoUsuario;
import br.com.fazponte.enums.TipoParticipacao;
import br.com.fazponte.enums.TipoCampanha;
import br.com.fazponte.enums.ModalidadeCampanha;
import br.com.fazponte.enums.TipoLocalCampanha;

import br.com.fazponte.repository.CampanhaRepository;
import br.com.fazponte.repository.OngRepository;

@Service
public class CampanhaService {

    private final CampanhaRepository campanhaRepository;
    private final OngRepository ongRepository;
    private final AtividadeVoluntariaService atividadeVoluntariaService;
    private final ProgramacaoCampanhaService programacaoCampanhaService;
    private final CartinhaService cartinhaService;

    public CampanhaService(
            CampanhaRepository campanhaRepository,
            OngRepository ongRepository,
            AtividadeVoluntariaService atividadeVoluntariaService,
            ProgramacaoCampanhaService programacaoCampanhaService,
            CartinhaService cartinhaService) {

        this.campanhaRepository = campanhaRepository;
        this.ongRepository = ongRepository;
        this.atividadeVoluntariaService = atividadeVoluntariaService;
        this.programacaoCampanhaService = programacaoCampanhaService;
        this.cartinhaService = cartinhaService;
    }

    // CONSULTAS PÚBLICAS

    // Lista só campanhas ativas e que ainda não passaram da data de encerramento.
    public List<Campanha> listarTodas() {
        return campanhaRepository.findByAtivoTrueAndStatus(
                        StatusCampanha.ATIVA
                )
                .stream()
                .filter(this::naoVencida)
                .toList();
    }

    public List<Campanha> listarPorOng(Long ongId) {
        return campanhaRepository.findByOngIdAndAtivoTrueAndStatus(
                        ongId,
                        StatusCampanha.ATIVA
                )
                .stream()
                .filter(this::naoVencida)
                .toList();
    }

    public Campanha buscarPorId(Long id) {
        return campanhaRepository.findById(id)
                .filter(Campanha::getAtivo)
                .filter(campanha ->
                        campanha.getStatus() == StatusCampanha.ATIVA)
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Campanha não encontrada."
                    )
                );
    }

    // Campanha sem data de encerramento (contínua) nunca vence.
    private boolean naoVencida(Campanha campanha) {
        return campanha.getDataFim() == null
                || !campanha.getDataFim().isBefore(LocalDate.now());
    }

    // CONSULTA INTERNA PARA GERENCIAMENTO

    private Campanha buscarCampanhaAtiva(Long id) {
        return campanhaRepository.findById(id)
                .filter(Campanha::getAtivo)
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Campanha não encontrada."
                    )
                );
    }

    // AUTENTICAÇÃO

    private Usuario obterResponsavelAutenticado() {

        var autenticacao = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (autenticacao == null ||
                !autenticacao.isAuthenticated()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Usuário não autenticado."
            );
        }

        Object principal = autenticacao.getPrincipal();

        if (!(principal instanceof Usuario usuario)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Usuário não autenticado."
            );
        }

        if (usuario.getTipoUsuario() != TipoUsuario.RESPONSAVEL_ONG) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Apenas responsáveis de ONG podem gerenciar campanhas."
            );
        }

        if (usuario.getOng() == null || !usuario.getOng().getAtivo()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Usuário não possui uma ONG ativa vinculada."
            );
        }

        return usuario;
    }

    private void validarPropriedadeDaCampanha(
            Campanha campanha,
            Usuario usuario) {

        if (campanha.getOng() == null ||
                !campanha.getOng().getId().equals(usuario.getOng().getId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Você não tem permissão para gerenciar esta campanha."
            );
        }
    }

    // VALIDAÇÃO DOS DADOS

    private void validarDadosBasicos(CampanhaCadastroDTO dados) {

        if (dados == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Os dados da campanha são obrigatórios."
            );
        }

        if (dados.getTitulo() == null || dados.getTitulo().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "O título da campanha é obrigatório."
            );
        }

        if (dados.getDescricao() == null || dados.getDescricao().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A descrição da campanha é obrigatória."
            );
        }

        if (dados.getTipoCampanha() == null ||
                dados.getTipoParticipacao() == null ||
                dados.getModalidade() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Tipo de campanha, tipo de participação e modalidade são obrigatórios."
            );
        }

        // LOCAL DA CAMPANHA
        validarLocal(
                dados.getTipoLocal(),
                dados.getLocalCidade(),
                dados.getLocalEstado(),
                dados.getLocalBairro(),
                dados.getLocalRua(),
                dados.getLocalNumero()
        );

        // CAMPANHA CONTÍNUA (as datas são ignoradas e gravadas como nulas)
        if (dados.getModalidade() == ModalidadeCampanha.CONTINUA) {
            return;
        }

        // EVENTOS PRECISAM DE DATA INICIAL
        if (dados.getDataInicio() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A data inicial é obrigatória para eventos."
            );
        }

        // EVENTO DE UM DIA
        if (dados.getModalidade() == ModalidadeCampanha.EVENTO_UM_DIA) {

            if (dados.getDataFim() == null ||
                    !dados.getDataFim().equals(dados.getDataInicio())) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Eventos de um dia precisam ter a mesma data inicial e final."
                );
            }
        }

        // EVENTO DE VÁRIOS DIAS
        if (dados.getModalidade() == ModalidadeCampanha.EVENTO_VARIOS_DIAS) {

            if (dados.getDataFim() == null ||
                    !dados.getDataFim().isAfter(dados.getDataInicio())) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Eventos de vários dias precisam ter uma data final posterior à data inicial."
                );
            }
        }

        // EVENTOS PRECISAM DE HORÁRIO DE INÍCIO E DE FIM
        validarHorarios(dados.getHorarioInicio(), dados.getHorarioFim());
    }

    private void validarCartinhasCadastro(CampanhaCadastroDTO dados) {

        boolean informouCartinhas = dados.getCartinhas() != null
                && !dados.getCartinhas().isEmpty();

        if (dados.getTipoCampanha() == TipoCampanha.APADRINHAMENTO_NATAL) {
            if (!informouCartinhas) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Cadastre pelo menos uma cartinha para campanhas de apadrinhamento de Natal."
                );
            }
            return;
        }

        if (informouCartinhas) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cartinhas só podem ser cadastradas em campanhas de apadrinhamento de Natal."
            );
        }
    }

    private void validarHorarios(LocalTime inicio, LocalTime fim) {

        if (inicio == null || fim == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Informe o horário de início e o horário de término do evento."
            );
        }

        if (!fim.isAfter(inicio)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "O horário de término deve ser depois do horário de início."
            );
        }
    }

    // O tipo de local é obrigatório. Para "outro endereço", o endereço
    // precisa estar completo. Sede e WhatsApp usam dados da própria ONG.
    private void validarLocal(
            TipoLocalCampanha tipoLocal,
            String cidade,
            String estado,
            String bairro,
            String rua,
            String numero) {

        if (tipoLocal == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Informe o local da campanha."
            );
        }

        if (tipoLocal != TipoLocalCampanha.OUTRO_ENDERECO) {
            return;
        }

        if (estaVazio(cidade) || estaVazio(estado) || estaVazio(bairro)
                || estaVazio(rua) || estaVazio(numero)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Preencha cidade, estado, bairro, rua e número do endereço da campanha."
            );
        }

        if (estado.trim().length() != 2) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "O estado deve ser informado com a sigla de 2 letras (UF)."
            );
        }
    }

    private boolean estaVazio(String valor) {
        return valor == null || valor.isBlank();
    }

    // Grava o local. Se não for "outro endereço", limpa os campos de
    // endereço para não ficar dado antigo na campanha.
    private void aplicarLocal(
            Campanha campanha,
            TipoLocalCampanha tipoLocal,
            String cidade,
            String estado,
            String bairro,
            String rua,
            String numero,
            String complemento) {

        campanha.setTipoLocal(tipoLocal);

        if (tipoLocal == TipoLocalCampanha.OUTRO_ENDERECO) {
            campanha.setLocalCidade(cidade.trim());
            campanha.setLocalEstado(estado.trim().toUpperCase());
            campanha.setLocalBairro(bairro.trim());
            campanha.setLocalRua(rua.trim());
            campanha.setLocalNumero(numero.trim());
            campanha.setLocalComplemento(
                    estaVazio(complemento) ? null : complemento.trim()
            );
        } else {
            campanha.setLocalCidade(null);
            campanha.setLocalEstado(null);
            campanha.setLocalBairro(null);
            campanha.setLocalRua(null);
            campanha.setLocalNumero(null);
            campanha.setLocalComplemento(null);
        }
    }

    // Campanha contínua não tem datas nem horários, mesmo que venham no pedido.
    private void aplicarPeriodo(
            Campanha campanha,
            ModalidadeCampanha modalidade,
            LocalDate dataInicio,
            LocalDate dataFim,
            LocalTime horarioInicio,
            LocalTime horarioFim) {

        campanha.setModalidade(modalidade);

        if (modalidade == ModalidadeCampanha.CONTINUA) {
            campanha.setDataInicio(null);
            campanha.setDataFim(null);
            campanha.setHorarioInicio(null);
            campanha.setHorarioFim(null);
        } else {
            campanha.setDataInicio(dataInicio);
            campanha.setDataFim(dataFim);
            campanha.setHorarioInicio(horarioInicio);
            campanha.setHorarioFim(horarioFim);
        }
    }

    // CADASTRO COMPLETO DA CAMPANHA

    @Transactional
    public Campanha cadastrar(CampanhaCadastroDTO dados, Long ongId) {

        validarDadosBasicos(dados);
        validarCartinhasCadastro(dados);

        Usuario usuario = obterResponsavelAutenticado();

        if (!usuario.getOng().getId().equals(ongId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Você só pode cadastrar campanhas para sua própria ONG."
            );
        }

        Ong ong = ongRepository.findByIdAndAtivoTrue(ongId)
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "ONG não encontrada."
                    )
                );

        Campanha campanha = new Campanha();

        campanha.setTitulo(dados.getTitulo().trim());
        campanha.setDescricao(dados.getDescricao().trim());
        campanha.setTipoCampanha(dados.getTipoCampanha());
        campanha.setTipoParticipacao(dados.getTipoParticipacao());

        aplicarPeriodo(
                campanha,
                dados.getModalidade(),
                dados.getDataInicio(),
                dados.getDataFim(),
                dados.getHorarioInicio(),
                dados.getHorarioFim()
        );

        campanha.setPrazoParticipacao(dados.getPrazoParticipacao());

        aplicarLocal(
                campanha,
                dados.getTipoLocal(),
                dados.getLocalCidade(),
                dados.getLocalEstado(),
                dados.getLocalBairro(),
                dados.getLocalRua(),
                dados.getLocalNumero(),
                dados.getLocalComplemento()
        );

        campanha.setImagemUrl(dados.getImagemUrl());

        campanha.setOng(ong);
        campanha.setAtivo(true);
        campanha.setStatus(StatusCampanha.ATIVA);

        Campanha campanhaSalva = campanhaRepository.save(campanha);

        // ATIVIDADES VOLUNTÁRIAS (opcional)

        if (dados.getAtividadesVoluntarias() != null &&
                !dados.getAtividadesVoluntarias().isEmpty()) {

            if (dados.getTipoParticipacao() == TipoParticipacao.DOACAO) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Campanhas somente de doação não podem possuir atividades voluntárias."
                );
            }

            for (AtividadeVoluntariaCadastroDTO atividadeDTO :
                    dados.getAtividadesVoluntarias()) {

                AtividadeVoluntaria atividade = new AtividadeVoluntaria();

                atividade.setTitulo(atividadeDTO.getTitulo());
                atividade.setDescricao(atividadeDTO.getDescricao());

                atividadeVoluntariaService.cadastrar(
                        atividade,
                        campanhaSalva.getId()
                );
            }
        }

        // PROGRAMAÇÃO DOS EVENTOS (opcional)

        if (dados.getProgramacoes() != null &&
                !dados.getProgramacoes().isEmpty()) {

            for (ProgramacaoCampanhaCadastroDTO programacaoDTO :
                    dados.getProgramacoes()) {

                ProgramacaoCampanha programacao = new ProgramacaoCampanha();

                programacao.setDataEvento(programacaoDTO.getDataEvento());
                programacao.setHorarioInicio(programacaoDTO.getHorarioInicio());
                programacao.setHorarioFim(programacaoDTO.getHorarioFim());

                programacaoCampanhaService.cadastrar(
                        programacao,
                        campanhaSalva.getId()
                );
            }
        }

        // CARTINHAS DE NATAL (obrigatórias com pelo menos 1 em APADRINHAMENTO_NATAL)

        if (dados.getCartinhas() != null && !dados.getCartinhas().isEmpty()) {

            for (CartinhaCadastroDTO cartinhaDTO : dados.getCartinhas()) {

                Cartinha cartinha = new Cartinha();

                cartinha.setTitulo(cartinhaDTO.getTitulo());
                cartinha.setMensagem(cartinhaDTO.getMensagem());
                cartinha.setSugestaoPresente(cartinhaDTO.getSugestaoPresente());
                cartinha.setImagemUrl(cartinhaDTO.getImagemUrl());

                cartinhaService.cadastrar(
                        cartinha,
                        campanhaSalva.getId()
                );
            }
        }

        return campanhaSalva;
    }

    // PUBLICAÇÃO

    @Transactional
    public Campanha publicar(Long id) {

        Usuario usuario = obterResponsavelAutenticado();

        Campanha campanha = buscarCampanhaAtiva(id);

        validarPropriedadeDaCampanha(campanha, usuario);

        if (campanha.getStatus() != StatusCampanha.RASCUNHO) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Somente campanhas em rascunho podem ser publicadas."
            );
        }

        campanha.setStatus(StatusCampanha.ATIVA);

        return campanhaRepository.save(campanha);
    }

    // ATUALIZAÇÃO

    @Transactional
    public Campanha atualizar(Long id, CampanhaCadastroDTO dados) {

        Usuario usuario = obterResponsavelAutenticado();

        Campanha campanha = buscarCampanhaAtiva(id);

        validarPropriedadeDaCampanha(campanha, usuario);

        validarDadosBasicos(dados);

        campanha.setTitulo(dados.getTitulo().trim());
        campanha.setDescricao(dados.getDescricao().trim());
        campanha.setTipoCampanha(dados.getTipoCampanha());
        campanha.setTipoParticipacao(dados.getTipoParticipacao());

        aplicarPeriodo(
                campanha,
                dados.getModalidade(),
                dados.getDataInicio(),
                dados.getDataFim(),
                dados.getHorarioInicio(),
                dados.getHorarioFim()
        );

        campanha.setPrazoParticipacao(dados.getPrazoParticipacao());

        aplicarLocal(
                campanha,
                dados.getTipoLocal(),
                dados.getLocalCidade(),
                dados.getLocalEstado(),
                dados.getLocalBairro(),
                dados.getLocalRua(),
                dados.getLocalNumero(),
                dados.getLocalComplemento()
        );

        campanha.setImagemUrl(
                estaVazio(dados.getImagemUrl())
                        ? null
                        : dados.getImagemUrl().trim()
        );

        return campanhaRepository.save(campanha);
    }

    // ATIVAR / DESATIVAR

    @Transactional
    public Campanha desativar(Long id) {

        Usuario usuario = obterResponsavelAutenticado();

        Campanha campanha = buscarCampanhaAtiva(id);

        validarPropriedadeDaCampanha(campanha, usuario);

        if (campanha.getStatus() != StatusCampanha.ATIVA) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Somente campanhas ativas podem ser desativadas."
            );
        }

        campanha.setStatus(StatusCampanha.ENCERRADA);

        return campanhaRepository.save(campanha);
    }

    @Transactional
    public Campanha ativar(Long id) {

        Usuario usuario = obterResponsavelAutenticado();

        Campanha campanha = buscarCampanhaAtiva(id);

        validarPropriedadeDaCampanha(campanha, usuario);

        if (campanha.getStatus() != StatusCampanha.ENCERRADA) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Somente campanhas desativadas podem ser ativadas novamente."
            );
        }

        if (!naoVencida(campanha)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Esta campanha já passou da data de encerramento. Edite as datas antes de ativá-la."
            );
        }

        campanha.setStatus(StatusCampanha.ATIVA);

        return campanhaRepository.save(campanha);
    }

    // EXCLUSÃO

    @Transactional
    public void excluir(Long id) {

        Usuario usuario = obterResponsavelAutenticado();

        Campanha campanha = buscarCampanhaAtiva(id);

        validarPropriedadeDaCampanha(campanha, usuario);

        campanha.setAtivo(false);

        campanhaRepository.save(campanha);
    }

    // CAMPANHAS DA PRÓPRIA ONG
    // Traz qualquer status (ativa, desativada, vencida), mas nunca as excluídas.
    // Ativas primeiro; dentro de cada grupo, as mais recentes antes.

    public List<Campanha> listarMinhasCampanhas() {

        Usuario usuario = obterResponsavelAutenticado();

        return campanhaRepository.findByOngIdAndAtivoTrue(
                        usuario.getOng().getId()
                )
                .stream()
                .sorted(Comparator
                        .comparing((Campanha c) ->
                                c.getStatus() != StatusCampanha.ATIVA)
                        .thenComparing(
                                Campanha::getDataCadastro,
                                Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    // Uma campanha da própria ONG (inclusive desativada), para a tela de edição.
    public Campanha buscarMinhaPorId(Long id) {

        Usuario usuario = obterResponsavelAutenticado();

        Campanha campanha = buscarCampanhaAtiva(id);

        validarPropriedadeDaCampanha(campanha, usuario);

        return campanha;
    }
}