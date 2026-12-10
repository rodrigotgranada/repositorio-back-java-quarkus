package dev.portfolio.api.modules.contact;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import io.quarkus.panache.common.Page;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.UUID;

/**
 * Repositorio Panache para mensagens de contato ordenadas das mais recentes.
 */
@ApplicationScoped
public class ContactMessageRepository implements PanacheRepositoryBase<ContactMessage, UUID> {

    public List<ContactMessage> findPaginated(int page, int size) {
        return findAll(Sort.descending("createdAt"))
                .page(Page.of(Math.max(page, 0), Math.max(size, 1)))
                .list();
    }
}
