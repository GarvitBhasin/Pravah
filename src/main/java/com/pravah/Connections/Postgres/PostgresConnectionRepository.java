package com.pravah.Connections.Postgres;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PostgresConnectionRepository extends JpaRepository<PostgresConnection, UUID> {}
    /*
           CREATE TABLE postgres_connections(
               id UUID PRIMARY_KEY,
               user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
               connection_name VARCHAR(255) NOT NULL,
               host VARCHAR(255) NOT NULL,
               port INT NOT NULL,
               database VARCHAR(255) NOT NULL,
               username VARCHAR(255) NOT NULL,
               encrypted_password TEXT NOT NULL,

               UNIQUE (user_id, connection_name)
           );
    */
