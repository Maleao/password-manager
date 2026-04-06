# 🔐 Vault — Gerenciador de Senhas

Um gerenciador de senhas local feito com Spring Boot e React.

## Sobre

O Vault é um gerenciador de senhas pessoal feito para rodar **localmente na sua máquina**. Sem nuvem, sem servidores de terceiros — suas senhas ficam criptografadas no seu próprio disco.

## Tecnologias

- **Backend:** Java 21 + Spring Boot + Spring Security + JWT
- **Frontend:** React + Vite + Tailwind CSS + Framer Motion
- **Criptografia:** AES-256 com derivação de chave a partir da senha mestra

## Rodando Localmente

### Pré-requisitos

- Java 21+
- Node 18+
- Maven

### Backend

```bash
mvn spring-boot:run
```

A API estará disponível em `http://localhost:8080`.

### Frontend

```bash
cd frontend
npm install
npm run dev
```

O app estará disponível em `http://localhost:5173`.

## Primeiro Uso

1. Inicie o backend e o frontend
2. Acesse `http://localhost:5173`
3. Crie uma senha mestra — **ela não pode ser recuperada, guarde com cuidado**
4. Comece a adicionar suas senhas

## Importante

- Este projeto foi feito para rodar **apenas localmente**
- O arquivo `vault.enc` contém seus dados criptografados e nunca é enviado ao git
- Não exponha a porta do backend à internet sem medidas de segurança adequadas
