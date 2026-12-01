package GeoGasto.web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * La raíz pública muestra la portada; el dashboard sigue en /index.html.
 */
@Controller
public class LandingController {

    @GetMapping("/")
    public String inicio() {
        return "redirect:/landing.html";
    }
}
