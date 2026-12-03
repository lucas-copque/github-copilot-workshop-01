# Architecture Overview

A aplicação é um monólito modular didático: cada desafio possui fronteira de pacote própria, mas compartilha o runtime Spring Boot e um H2 efêmero. A separação permite que o instrutor demonstre evolução incremental sem esconder o contexto de negócio.
