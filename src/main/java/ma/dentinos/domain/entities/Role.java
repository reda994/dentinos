package ma.dentinos.domain.entities;

import ma.dentinos.domain.enums.RoleType;
import java.util.Objects;

public class Role {
    private final RoleType type;

    public Role(RoleType type) { this.type = Objects.requireNonNull(type); }
    public RoleType getType() { return type; }
    @Override public boolean equals(Object other) { return other instanceof Role role && type == role.type; }
    @Override public int hashCode() { return type.hashCode(); }
    @Override public String toString() { return type.name(); }
}
