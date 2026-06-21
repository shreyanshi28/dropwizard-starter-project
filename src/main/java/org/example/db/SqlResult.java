package org.example.db;

import java.util.List;

public class SqlResult<T> {

    private final List<T> rows;
    private final int rowsAffected;
    private final Long generatedId;

    public SqlResult(
            List<T> rows,
            int rowsAffected,
            Long generatedId) {

        this.rows = rows;
        this.rowsAffected = rowsAffected;
        this.generatedId = generatedId;
    }

    public List<T> getRows() {
        return rows;
    }

    public int getRowsAffected() {
        return rowsAffected;
    }

    public Long getGeneratedId() {
        return generatedId;
    }

    public boolean hasRows() {
        return rows != null && !rows.isEmpty();
    }

    public T firstRow() {
        return hasRows()
                ? rows.get(0)
                : null;
    }
}