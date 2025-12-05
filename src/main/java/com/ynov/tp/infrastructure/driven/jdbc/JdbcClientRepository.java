package com.ynov.tp.infrastructure.driven.jdbc;

import com.ynov.tp.domain.model.Client;
import com.ynov.tp.domain.model.Client.Name;
import com.ynov.tp.domain.model.Client.ClientId;
import com.ynov.tp.domain.port.ClientRepository;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class JdbcClientRepository implements ClientRepository {

    private final NamedParameterJdbcTemplate jdbc;

    public JdbcClientRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static class ClientRowMapper implements RowMapper<Client> {
        @Override
        public Client mapRow(ResultSet rs, int rowNum) throws SQLException {
            return new Client(
                    new ClientId(rs.getString("id")),
                    new Name(rs.getString("first_name")),
                    new Name(rs.getString("last_name"))
            );
        }
    }

    private static final ClientRowMapper ROW_MAPPER = new ClientRowMapper();

    @Override
    public List<Client> findAll() {
        String sql = """
                SELECT id, first_name, last_name
                FROM clients
                ORDER BY last_name, first_name
                """;
        return jdbc.query(sql, ROW_MAPPER);
    }

    @Override
    public Client save(Client client) {
        String sql = """
            INSERT INTO clients(id, first_name, last_name)
            VALUES (:id, :firstName, :lastName)
            ON CONFLICT (id) DO UPDATE
            SET first_name = EXCLUDED.first_name,
                last_name  = EXCLUDED.last_name
            """;

        Map<String, Object> params = Map.of(
                "id", client.id().value(),
                "firstName", client.firstName().value(),
                "lastName", client.lastName().value()
        );

        jdbc.update(sql, params);
        return client;
    }

    @Override
    public boolean existsBy(Name firstName, Name lastName) {
        String sql = """
                SELECT COUNT(*)
                FROM clients
                WHERE lower(first_name) = lower(:firstName)
                  AND lower(last_name)  = lower(:lastName)
                """;

        Map<String, Object> params = Map.of(
                "firstName", firstName.value(),
                "lastName", lastName.value()
        );

        Long count = jdbc.queryForObject(sql, params, Long.class);
        return count != null && count > 0;
    }

    @Override
    public Optional<Client> findById(ClientId id) {
        String sql = """
                SELECT id, first_name, last_name
                FROM clients
                WHERE id = :id
                """;

        List<Client> results = jdbc.query(
                sql,
                Map.of("id", id.value()),
                ROW_MAPPER
        );

        return results.isEmpty()
                ? Optional.empty()
                : Optional.of(results.getFirst());
    }
}
