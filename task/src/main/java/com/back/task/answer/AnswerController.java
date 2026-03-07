package com.back.task.answer;


import com.back.task.question.Question;
import com.back.task.question.QuestionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/answer")
@RequiredArgsConstructor
public class AnswerController {

    private final AnswerService answerService;

    private final QuestionService questionService;

    @GetMapping("/create/{id}")
    public String create() {
        return "question_detail";
    }

    @PostMapping("/create/{id}")
    public String createAnswer(Model model,
                               @PathVariable("id") int id,
                               @Valid AnswerForm answerForm,
                               BindingResult bindingResult) {

        Question question = questionService.getQuestion(id);

        if (bindingResult.hasErrors()) {
            model.addAttribute("question", question);
            return "question_detail";
        }

        answerService.create(question,answerForm.getContent());


        return String.format("redirect:/question/detail/%s", id);
    }


}
