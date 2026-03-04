package com.mysite.sbb;

import com.mysite.sbb.category.CategoryRepository;
import com.mysite.sbb.category.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class DataLoader implements ApplicationRunner {
    private final CategoryService categoryService;
    private final CategoryRepository categoryRepository;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        if (categoryRepository.count() == 0) {
            categoryService.create("질문답변");
            categoryService.create("강좌");
            categoryService.create("자유게시판");
        }
    }
}
