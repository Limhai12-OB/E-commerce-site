package app.commerce.catalog.internal;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import app.commerce.shared.web.PageRequests;
import app.commerce.shared.web.PageResponse;
import app.commerce.shared.web.Versions;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Category administration, EP-CAT-02 to EP-CAT-05 with the Task 15A additions (detail, paginated search). */
@RestController
@RequestMapping("/api/v1/admin/categories")
class CategoryController {

    private final CategoryService categories;

    CategoryController(CategoryService categories) {
        this.categories = categories;
    }

    @GetMapping
    List<CategoryService.TreeNode> tree() {
        return categories.tree();
    }

    @GetMapping("/search")
    PageResponse<CategoryService.CategoryView> search(@RequestParam(required = false) String q,
            @RequestParam(required = false) Boolean active, @RequestParam(required = false) UUID parentId,
            @RequestParam(defaultValue = "false") boolean roots, @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return categories.search(q, active, parentId, roots, PageRequests.page(page), PageRequests.size(size));
    }

    @PostMapping
    ResponseEntity<CategoryService.CategoryView> create(@RequestBody CategoryService.CategoryInput body) {
        var created = categories.create(body);
        return ResponseEntity.created(URI.create("/api/v1/admin/categories/" + created.id()))
            .eTag(Versions.etag(created.version())).body(created);
    }

    @GetMapping("/{id}")
    ResponseEntity<CategoryService.CategoryView> get(@PathVariable UUID id) {
        var view = categories.get(id);
        return ResponseEntity.ok().eTag(Versions.etag(view.version())).body(view);
    }

    @PutMapping("/{id}")
    ResponseEntity<CategoryService.CategoryView> update(@PathVariable UUID id,
            @RequestHeader(value = "If-Match", required = false) String ifMatch,
            @RequestBody CategoryService.CategoryInput body) {
        var view = categories.update(id, Versions.required(ifMatch), body);
        return ResponseEntity.ok().eTag(Versions.etag(view.version())).body(view);
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> delete(@PathVariable UUID id) {
        categories.delete(id);
        return ResponseEntity.noContent().build();
    }
}
