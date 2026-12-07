package app.commerce.access.internal;

import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import app.commerce.access.StaffDirectory.RoleRef;
import app.commerce.shared.security.Permission;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/** Reads of the access tables shared by the services of this module. */
@Component
class StaffQueries {

    private final JdbcClient jdbc;

    StaffQueries(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    Optional<StaffRow> find(UUID id) {
        return jdbc.sql("select " + StaffRow.COLUMNS + " from staff_account where id = :id").param("id", id)
            .query(StaffRow::map).optional();
    }

    Optional<StaffRow> lock(UUID id) {
        return jdbc.sql("select " + StaffRow.COLUMNS + " from staff_account where id = :id for update")
            .param("id", id).query(StaffRow::map).optional();
    }

    List<RoleRef> roles(UUID staffId) {
        return jdbc.sql("""
                select r.id, r.code, r.name from staff_role_assignment a join role r on r.id = a.role_id
                where a.staff_id = :id order by r.name""")
            .param("id", staffId)
            .query((rs, n) -> new RoleRef(rs.getObject("id", UUID.class), rs.getString("code"), rs.getString("name")))
            .list();
    }

    /** The union of the permissions of all roles held (FR-STA-004). */
    Set<Permission> permissions(UUID staffId) {
        Set<Permission> result = EnumSet.noneOf(Permission.class);
        jdbc.sql("""
                select distinct rp.permission_code from staff_role_assignment a
                join role_permission rp on rp.role_id = a.role_id where a.staff_id = :id""")
            .param("id", staffId).query(String.class).list()
            .forEach(code -> Permission.fromCode(code).ifPresent(result::add));
        return result;
    }

    Set<Permission> rolePermissions(UUID roleId) {
        Set<Permission> result = EnumSet.noneOf(Permission.class);
        jdbc.sql("select permission_code from role_permission where role_id = :id").param("id", roleId)
            .query(String.class).list().forEach(code -> Permission.fromCode(code).ifPresent(result::add));
        return result;
    }

    /** Active staff members holding a permission through any role. */
    long activeHolders(Permission permission) {
        return jdbc.sql("""
                select count(distinct s.id) from staff_account s
                join staff_role_assignment a on a.staff_id = s.id
                join role_permission rp on rp.role_id = a.role_id
                where s.status = 'ACTIVE' and rp.permission_code = :code""")
            .param("code", permission.name()).query(Long.class).single();
    }
}
