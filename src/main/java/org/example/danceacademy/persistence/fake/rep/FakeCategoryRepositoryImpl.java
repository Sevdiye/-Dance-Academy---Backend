//package org.example.danceacademy.persistence.fake.rep;
//
//import org.example.danceacademy.domain.Category;
//import org.example.danceacademy.persistence.CategoryRepository;
//import org.springframework.stereotype.Repository;
//
//import java.util.ArrayList;
//import java.util.Collections;
//import java.util.List;
//import java.util.Optional;
//
//public class FakeCategoryRepositoryImpl implements CategoryRepository {
//
//    private static long nextId = 1;
//    private final List<Category> savedCategories;
//
//    public FakeCategoryRepositoryImpl() {
//        this.savedCategories = new ArrayList<>();
//        this.create(new Category(null, "Hip Hop"));
//        this.create(new Category(null, "Ballet"));
//        this.create(new Category(null, "Jazz"));
//    }
//
//    @Override
//    public boolean existsByName(String categoryName) {
//        for (Category category : savedCategories) {
//            if (category.getName().equalsIgnoreCase(categoryName)) {
//                return true;
//            }
//        }
//        return false;
//    }
//
//    @Override
//    public List<Category> getAll(String categoryName) {
//        List<Category> result = new ArrayList<>();
//        for (Category category : savedCategories) {
//            if (categoryName == null || category.getName().toLowerCase().contains(categoryName.toLowerCase())) {
//                result.add(category);
//            }
//        }
//        return result;
//    }
//
//    @Override
//    public long create(Category category) {
//        category.setId(nextId++);
//        savedCategories.add(category);
//        return category.getId();
//    }
//
//    @Override
//    public void update(Category category) {
//        Optional<Category> categoryOptional = get(category.getId());
//        if (categoryOptional.isPresent()) {
//            Category existingCategory = categoryOptional.get();
//            existingCategory.setName(category.getName());
//        }
//    }
//
//    @Override
//    public void delete(long categoryId) {
//        Optional<Category> categoryOptional = get(categoryId);
//        categoryOptional.ifPresent(savedCategories::remove);
//    }
//
//    @Override
//    public List<Category> getAll() {
//        return Collections.unmodifiableList(savedCategories);
//    }
//
//    @Override
//    public Optional<Category> get(long categoryId) {
//        for (Category category : savedCategories) {
//            if (category.getId() == categoryId) {
//                return Optional.of(category);
//            }
//        }
//        return Optional.empty();
//    }
//}
