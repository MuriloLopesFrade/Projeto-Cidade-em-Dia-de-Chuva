package br.com.fiap.murilo561545.controller;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.NoSuchElementException;
@ControllerAdvice
public class TratadorDeErros {

    @ExceptionHandler({NoSuchElementException.class, IllegalArgumentException.class})
    public String tratar(RuntimeException e, Model model) {
        model.addAttribute("mensagem", e.getMessage());
        return "erro";
    }
}
