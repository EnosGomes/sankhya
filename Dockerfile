# Usa a imagem oficial do PostgreSQL
FROM postgres:16

# Define variáveis de ambiente do banco
ENV POSTGRES_DB=integracao_sankhya
ENV POSTGRES_USER=postgres
ENV POSTGRES_PASSWORD=aluno

# Expõe a porta padrão do PostgreSQL
EXPOSE 5432
