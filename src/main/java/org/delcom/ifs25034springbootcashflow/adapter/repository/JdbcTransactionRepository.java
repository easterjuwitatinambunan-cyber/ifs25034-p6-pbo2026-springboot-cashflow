package org.delcom.ifs25034springbootcashflow.adapter.repository;

import org.delcom.ifs25034springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25034springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25034springbootcashflow.domain.repository.ITransactionRepository;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

public class JdbcTransactionRepository implements ITransactionRepository {

    private static final String COLUMNS = "id, user_id, description, amount, type, proof_path, created_at";
    private static final String NEWEST_FIRST = " ORDER BY created_at DESC, id DESC";

    private static final RowMapper<Transaction> MAPPER = (rs, rowNum) -> new Transaction(
            rs.getInt("id"),
            rs.getInt("user_id"),
            rs.getString("description"),
            rs.getLong("amount"),
            TransactionType.valueOf(rs.getString("type")),
            rs.getString("proof_path"),
            rs.getTimestamp("created_at").toLocalDateTime());

    private final JdbcTemplate jdbc;

    public JdbcTransactionRepository(DataSource dataSource) {
        this.jdbc = new JdbcTemplate(dataSource);
    }

    @Override
    public Transaction save(Transaction t) {
        if (t.getId() == null) {
            KeyHolder keys = new GeneratedKeyHolder();
            jdbc.update(con -> {
                PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO transactions (user_id, description, amount, type, proof_path, created_at) "
                                + "VALUES (?, ?, ?, ?, ?, ?)",
                        Statement.RETURN_GENERATED_KEYS);
                ps.setInt(1, t.getUserId());
                ps.setString(2, t.getDescription());
                ps.setLong(3, t.getAmount());
                ps.setString(4, t.getType().name());
                ps.setString(5, t.getProofPath());
                ps.setTimestamp(6, Timestamp.valueOf(t.getCreatedAt()));
                return ps;
            }, keys);
            t.setId(((Number) keys.getKeyList().get(0).get("id")).intValue());
        } else {
            jdbc.update("UPDATE transactions SET proof_path = ? WHERE id = ?", t.getProofPath(), t.getId());
        }
        return t;
    }

    @Override
    public Optional<Transaction> findById(Integer id) {
        return jdbc.query("SELECT " + COLUMNS + " FROM transactions WHERE id = ?", MAPPER, id)
                .stream().findFirst();
    }

    @Override
    public List<Transaction> findAll() {
        return jdbc.query("SELECT " + COLUMNS + " FROM transactions" + NEWEST_FIRST, MAPPER);
    }

    @Override
    public boolean deleteById(Integer id) {
        return jdbc.update("DELETE FROM transactions WHERE id = ?", id) > 0;
    }

    @Override
    public List<Transaction> findByUserId(int userId) {
        return jdbc.query("SELECT " + COLUMNS + " FROM transactions WHERE user_id = ?" + NEWEST_FIRST,
                MAPPER, userId);
    }
}
