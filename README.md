# 🛡️ MedTechPrev — Gestão de Manutenção Preventiva de TI Hospitalar

![Java](https://img.shields.io/badge/Java-17-007396?style=for-the-badge&logo=java&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.x-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15%2B-4169E1?style=for-the-badge&logo=postgresql&logoColor=white)
![TailwindCSS](https://img.shields.io/badge/Tailwind_CSS-3.x-06B6D4?style=for-the-badge&logo=tailwindcss&logoColor=white)
![Status](https://img.shields.io/badge/Status-Em_Desenvolvimento-amber?style=for-the-badge)

Sistema SaaS Enterprise para controle, inventário e execução de manutenções preventivas semestrais de infraestrutura de TI em ambiente hospitalar. Projetado para garantir alta disponibilidade de desktops, impressoras HP e estações críticas em setores como **UTI**, **Centro Cirúrgico** e **Pronto Socorro**.

---

## 📸 Visão Geral do Sistema

O **MedTechPrev** possui uma interface **Dark Theme Enterprise** limpa e responsiva, dividida em fluxos dedicados para acompanhamento e gestão:

- 📊 **Dashboard & Execução (`dashboard.html`):** Visualização de métricas (KPIs semestrais), barra de progresso, tabela interativa de preventivas e feed de **Audit Log ao vivo**.
- 🖥️ **Inventário de Equipamentos (`equipments.html`):** Cadastro detalhado de ativos de TI com patrimônio, número de série, setor hospitalar, IP/Hostname e criticidade.
- 📝 **Catálogo Mestre de Checklist (`services.html`):** Cadastro de procedimentos personalizados (ex: *"Abrir computador e limpar poeira"*), com parâmetros de periodicidade, criticidade e orientações técnicas.
- 🔐 **Segurança & Autenticação (`login.html` / `register.html`):** Tela de login de operadores e fluxo de cadastro com validação de senha rígida em tempo real.

---

## ✨ Principais Funcionalidades

- **Laudos Técnicos com Hash SHA256:** Geração e visualização de laudos técnicos completos por equipamento com autenticidade digital.
- **Formulário Dinâmico por Serviço:** Preenchimento individualizado de cada item do checklist com seletores de *Execução (Feito/Não feito)*, *Período (Mensal/Semestral/Anual)*, *Situação (Ok/Não Ok)* e *Observação*.
- **Validação de Senha em Tempo Real:** Motor de validação no cadastro que bloqueia o formulário até que 5 regras rígidas de segurança (Letra maiúscula, minúscula, especial, sem sequências e sem partes do nome) e o aceite dos termos sejam atendidos.
- **Sincronização & Exportação `.XLSX`:** Simulação de sincronização automática com planilhas de auditoria hospitalar e botão para download.
- **Persistência Reativa (Frontend):** Sincronização entre telas utilizando `localStorage`.

---

## 🛠️ Stack Tecnológica

### Frontend
- **HTML5 & CSS3** (Semantic Layout)
- **Tailwind CSS v3** (Utility-first styling Dark Theme Slate/Hospital Blue)
- **Vanilla JavaScript (ES6+)** (Zero frameworks pesados, carregamento instantâneo)
- **Lucide Icons** (Biblioteca de ícones vetoriais modernos)
- **Google Fonts (Inter)** (Tipografia SaaS corporativa)

### Backend (Arquitetura Projetada)
- **Java 17 / Spring Boot 3.x**
- **Spring Data JPA & Hibernate**
- **Spring Security + JWT (JSON Web Tokens)**
- **PostgreSQL 15+**
- **Apache POI** (Geração e escrita de planilhas `.xlsx`)
- **Jakarta Validation** (Validação declarativa de DTOs)

---

## 📁 Estrutura de Arquivos do Projeto

```text
medtechprev/
├── frontend/
│   ├── login.html           # Tela de Autenticação de Operadores
│   ├── register.html        # Tela de Solicitação de Cadastro com Validação de Senha
│   ├── dashboard.html       # Dashboard Principal & Execução de Preventivas
│   ├── services.html        # Cadastro do Catálogo Mestre de Checklist
│   └── equipments.html      # Cadastro & Inventário de Hardware
│
└── backend/
    ├── src/main/java/br/com/medtechprev/api/
    │   ├── config/          # Security, JWT, CORS e JPA
    │   ├── controller/      # Auth, Equipamento, ServicoChecklist, Manutencao, Relatorio
    │   ├── dto/             # Request & Response Data Transfer Objects
    │   ├── model/           # Entidades JPA (Usuario, Equipamento, Manutencao, AuditLog)
    │   ├── repository/      # Interfaces Spring Data JPA
    │   └── service/         # Regras de Negócio e Exportação Excel
    └── src/main/resources/
        └── application.properties
```

---

## 🗄️ Modelo Relacional do Banco de Dados (PostgreSQL)

O banco de dados relacional foi estruturado da seguinte forma:

- **`tb_usuarios`**: Armazena dados dos técnicos e operadores de TI.
- **`tb_equipamentos`**: Mapeia o inventário de hardware e localização hospitalar.
- **`tb_servicos_checklist`**: Catálogo mestre dos procedimentos cadastrados.
- **`tb_manutencoes`**: Cabeçalho das ordens de manutenção semestrais com Hash SHA256.
- **`tb_manutencao_itens`**: Itens avaliados individualmente no formulário de preventiva.
- **`tb_logs_auditoria`**: Timeline de eventos em tempo real.

---

## 🚀 Como Executar o Projeto

### 1. Frontend (Pronto para Execução)
1. Clone este repositório:
   ```bash
   git clone https://github.com/seu-usuario/medtechprev.git
   ```
2. Abra qualquer um dos arquivos `.html` (ex: `login.html` ou `dashboard.html`) diretamente no seu navegador de preferência ou utilize a extensão **Live Server** no VS Code.

### 2. Backend (Spring Boot + PostgreSQL)
1. Certifique-se de ter o **JDK 17** e o **PostgreSQL** instalados.
2. Crie o banco de dados no PostgreSQL:
   ```sql
   CREATE DATABASE medtechprev_db;
   ```
3. Configure as credenciais no arquivo `src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:postgresql://localhost:5432/medtechprev_db
   spring.datasource.username=seu_usuario
   spring.datasource.password=sua_senha
   ```
4. Execute o projeto via Maven ou na sua IDE (IntelliJ IDEA):
   ```bash
   mvn spring-boot:run
   ```

---

## ✒️ Autor

Desenvolvido por **Guilherme Ares**  
*Auxiliar / Analista de Suporte Técnico em TI Hospitalar*

---
