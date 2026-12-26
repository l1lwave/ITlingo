package com.itlingo;

import org.hibernate.dialect.MySQLDialect;
import org.hibernate.engine.jdbc.dialect.spi.DialectResolutionInfo;

/**
 * MySQL dialect that generates no CHECK constraints (F5), set as {@code hibernate.dialect} in application.yml.
 *
 * <p>Since version 7 Hibernate also adds {@code CHECK (col in (...enum values...))} to enum columns with an
 * attribute converter, and {@code CHECK (position >= 0)} to list index columns. {@code ddl-auto: update} never
 * changes an existing constraint, so an enum value added later would make every insert of it fail, and a new
 * database would differ from an existing one. Hibernate has no setting to switch these constraints off.
 */
public class NoCheckMySQLDialect extends MySQLDialect {

    /** Used by Hibernate on a real start: takes the server version and settings from the connection. */
    public NoCheckMySQLDialect(DialectResolutionInfo info) {
        super(info);
    }

    @Override
    public boolean supportsColumnCheck() {
        return false;
    }

    // Without this, Hibernate moves the column checks to the table definition.
    @Override
    public boolean supportsTableCheck() {
        return false;
    }
}
