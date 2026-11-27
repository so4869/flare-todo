package im.flare.todo.service;

import im.flare.todo.dto.CategoryOrderRequest;
import im.flare.todo.dto.CategoryRequest;
import im.flare.todo.entity.Category;
import im.flare.todo.entity.User;
import im.flare.todo.repository.CategoryRepository;
import im.flare.todo.repository.TodoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final TodoRepository todoRepository;

    public List<Category> getCategories(User user) {
        return categoryRepository.findByUserOrderBySortOrderAscIdAsc(user);
    }

    public Map<Long, Long> getTodoCountByCategory(User user) {
        return todoRepository.countTodosPerCategory(user).stream()
                .collect(Collectors.toMap(row -> (Long) row[0], row -> (Long) row[1]));
    }

    @Transactional
    public Category addCategory(CategoryRequest request, User user) {
        int nextOrder = categoryRepository.findByUserOrderBySortOrderAscIdAsc(user).size();
        Category category = Category.builder()
                .name(request.getName())
                .user(user)
                .sortOrder(nextOrder)
                .build();
        return categoryRepository.save(category);
    }

    @Transactional
    public Category renameCategory(Long id, String name, User user) {
        String trimmed = name == null ? "" : name.trim();
        if (trimmed.isEmpty()) throw new IllegalArgumentException("카테고리 이름을 입력하세요.");
        if (trimmed.length() > 50) throw new IllegalArgumentException("카테고리 이름은 50자 이하여야 합니다.");
        Category category = categoryRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new IllegalArgumentException("카테고리를 찾을 수 없습니다."));
        category.setName(trimmed);
        return categoryRepository.save(category);
    }

    @Transactional
    public void deleteCategory(Long id, User user) {
        Category category = categoryRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new IllegalArgumentException("카테고리를 찾을 수 없습니다."));
        categoryRepository.delete(category);
    }

    @Transactional
    public void updateOrder(CategoryOrderRequest request, User user) {
        List<Long> ids = request.getCategoryIds();
        for (int i = 0; i < ids.size(); i++) {
            final int order = i;
            categoryRepository.findByIdAndUser(ids.get(i), user)
                    .ifPresent(cat -> {
                        cat.setSortOrder(order);
                        categoryRepository.save(cat);
                    });
        }
    }
}
