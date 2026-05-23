package com.autobots.automanager;

import java.util.Calendar;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.autobots.automanager.entidades.Cliente;
import com.autobots.automanager.entidades.Credencial;
import com.autobots.automanager.entidades.CredencialUsuarioSenha;
import com.autobots.automanager.entidades.Documento;
import com.autobots.automanager.entidades.Endereco;
import com.autobots.automanager.entidades.Telefone;
import com.autobots.automanager.entidades.Usuario;
import com.autobots.automanager.enumeracoes.PerfilUsuario;
import com.autobots.automanager.repositorios.ClienteRepositorio;
import com.autobots.automanager.repositorios.UsuarioRepositorio;

@SpringBootApplication
public class AutomanagerApplication {

	public static void main(String[] args) {
		SpringApplication.run(AutomanagerApplication.class, args);
	}

	@Component
	public static class Runner implements ApplicationRunner {
		@Autowired
		public ClienteRepositorio repositorio;
		@Autowired
		public UsuarioRepositorio usuarioRepositorio;
		@Autowired
		public PasswordEncoder codificadorSenha;

		@Override
		public void run(ApplicationArguments args) throws Exception {
			Calendar calendario = Calendar.getInstance();
			calendario.set(2002, 05, 15);

			Cliente cliente = new Cliente();
			cliente.setNome("Pedro Alcântara de Bragança e Bourbon");
			cliente.setDataCadastro(Calendar.getInstance().getTime());
			cliente.setDataNascimento(calendario.getTime());
			cliente.setNomeSocial("Dom Pedro");
			
			Telefone telefone = new Telefone();
			telefone.setDdd("21");
			telefone.setNumero("981234576");
			cliente.getTelefones().add(telefone);
			
			Endereco endereco = new Endereco();
			endereco.setEstado("Rio de Janeiro");
			endereco.setCidade("Rio de Janeiro");
			endereco.setBairro("Copacabana");
			endereco.setRua("Perdão pela AV1 gersão");
			endereco.setNumero("1702");
			endereco.setCodigoPostal("22021001");
			endereco.setInformacoesAdicionais("Hotel Copacabana palace");
			cliente.setEndereco(endereco);
			
			Documento rg = new Documento();
			rg.setTipo("RG");
			rg.setNumero("1500");
			
			Documento cpf = new Documento();
			cpf.setTipo("RG");
			cpf.setNumero("00000000001");
			
			cliente.getDocumentos().add(rg);
			cliente.getDocumentos().add(cpf);
			
			repositorio.save(cliente);

			cadastrarUsuarioInicial("Administrador AV4", "admin", PerfilUsuario.ADMINISTRADOR);
			cadastrarUsuarioInicial("Gerente AV4", "gerente", PerfilUsuario.GERENTE);
			cadastrarUsuarioInicial("Vendedor AV4", "vendedor", PerfilUsuario.VENDEDOR);
			cadastrarUsuarioInicial("Cliente AV4", "cliente", PerfilUsuario.CLIENTE, "gswpiorcliente");
		}

		private void cadastrarUsuarioInicial(String nome, String nomeUsuario, PerfilUsuario perfil) {
			cadastrarUsuarioInicial(nome, nomeUsuario, perfil, "123456");
		}

		private void cadastrarUsuarioInicial(String nome, String nomeUsuario, PerfilUsuario perfil, String senha) {
			if (usuarioInicialExiste(nomeUsuario)) {
				return;
			}

			Usuario usuario = new Usuario();
			usuario.setNome(nome);
			usuario.getPerfis().add(perfil);

			CredencialUsuarioSenha credencial = new CredencialUsuarioSenha();
			credencial.setNomeUsuario(nomeUsuario);
			credencial.setSenha(codificadorSenha.encode(senha));
			credencial.setCriacao(Calendar.getInstance().getTime());
			credencial.setInativo(false);

			usuario.getCredenciais().add(credencial);
			usuarioRepositorio.save(usuario);
		}

		private boolean usuarioInicialExiste(String nomeUsuario) {
			for (Usuario usuario : usuarioRepositorio.findAll()) {
				for (Credencial credencial : usuario.getCredenciais()) {
					if (credencial instanceof CredencialUsuarioSenha) {
						CredencialUsuarioSenha usuarioSenha = (CredencialUsuarioSenha) credencial;

						if (usuarioSenha.getNomeUsuario().equals(nomeUsuario)) {
							return true;
						}
					}
				}
			}
			return false;
		}
	}

}
