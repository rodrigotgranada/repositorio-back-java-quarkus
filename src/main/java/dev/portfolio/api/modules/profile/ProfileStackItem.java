package dev.portfolio.api.modules.profile;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.UUID;

/**
 * Item de tecnologia/competencia vinculado ao perfil do desenvolvedor.
 */
@Entity
@Table(name = "profile_stack_items")
public class ProfileStackItem {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "profile_id", nullable = false)
    private DeveloperProfile profile;

    @Column(name = "category", nullable = false, length = 80)
    private String category;

    @Column(name = "name", nullable = false, length = 80)
    private String name;

    @Column(name = "display_order", nullable = false)
    private int displayOrder;

    protected ProfileStackItem() {
        // Requerido pelo Hibernate ORM
    }

    public static ProfileStackItem create(DeveloperProfile profile, String category, String name, int displayOrder) {
        ProfileStackItem item = new ProfileStackItem();
        item.id = UUID.randomUUID();
        item.profile = profile;
        item.category = category.trim();
        item.name = name.trim();
        item.displayOrder = displayOrder;
        return item;
    }

    public UUID getId() {
        return id;
    }

    public String getCategory() {
        return category;
    }

    public String getName() {
        return name;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }
}
