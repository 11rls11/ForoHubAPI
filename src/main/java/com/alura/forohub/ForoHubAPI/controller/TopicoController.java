package com.alura.forohub.ForoHubAPI.controller;

import com.alura.forohub.ForoHubAPI.domain.curso.CursoRepository;
import com.alura.forohub.ForoHubAPI.domain.topico.*;
import com.alura.forohub.ForoHubAPI.domain.usuario.UsuarioRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Optional;

@RestController
@RequestMapping("/topicos")
public class TopicoController {

    @Autowired
    private TopicoRepository topicoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private CursoRepository cursoRepository;

    @PostMapping
    @Transactional
    public ResponseEntity registrarTopico(@RequestBody @Valid DatosRegistroTopico datos, UriComponentsBuilder uriComponentsBuilder) {
        // Verificar si ya existe un tópico con el mismo título y mensaje
        if (topicoRepository.existsByTituloAndMensaje(datos.titulo(), datos.mensaje())) {
            return ResponseEntity.badRequest().body("Ya existe un tópico con el mismo título y mensaje");
        }

        var autor = usuarioRepository.findById(datos.autorId()).orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        var curso = cursoRepository.findById(datos.cursoId()).orElseThrow(() -> new RuntimeException("Curso no encontrado"));

        var topico = new Topico(datos, autor, curso);
        topicoRepository.save(topico);

        var uri = uriComponentsBuilder.path("/topicos/{id}").buildAndExpand(topico.getId()).toUri();

        return ResponseEntity.created(uri).body(new DatosDetalleTopico(topico));
    }

    @GetMapping
    public ResponseEntity<Page<DatosListaTopico>> listarTopicos(
            @PageableDefault(size = 10, sort = {"fechaCreacion"}) Pageable paginacion,
            @RequestParam(required = false) String curso,
            @RequestParam(required = false) Integer ano) {

        Page<DatosListaTopico> page;

        if (curso != null && ano != null) {
            page = topicoRepository.findByCursoNombreAndAno(curso, ano, paginacion).map(DatosListaTopico::new);
        } else if (curso != null) {
            page = topicoRepository.findByCursoNombre(curso, paginacion).map(DatosListaTopico::new);
        } else if (ano != null) {
            page = topicoRepository.findByAno(ano, paginacion).map(DatosListaTopico::new);
        } else {
            page = topicoRepository.findAll(paginacion).map(DatosListaTopico::new);
        }

        return ResponseEntity.ok(page);
    }

    @GetMapping("/{id}")
    public ResponseEntity detallarTopico(@PathVariable Long id) {
        Optional<Topico> topico = topicoRepository.findById(id);
        if (topico.isPresent()) {
            return ResponseEntity.ok(new DatosDetalleTopico(topico.get()));
        }
        return ResponseEntity.notFound().build();
    }

    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity actualizarTopico(@PathVariable Long id, @RequestBody @Valid DatosActualizacionTopico datos) {
        Optional<Topico> topicoOpt = topicoRepository.findById(id);
        if (topicoOpt.isPresent()) {
            var topico = topicoOpt.get();

            // Verificar duplicados si se cambia título o mensaje
            if (datos.titulo() != null || datos.mensaje() != null) {
                String nuevoTitulo = datos.titulo() != null ? datos.titulo() : topico.getTitulo();
                String nuevoMensaje = datos.mensaje() != null ? datos.mensaje() : topico.getMensaje();

                if (!topico.getTitulo().equals(nuevoTitulo) || !topico.getMensaje().equals(nuevoMensaje)) {
                    if (topicoRepository.existsByTituloAndMensaje(nuevoTitulo, nuevoMensaje)) {
                        return ResponseEntity.badRequest().body("Ya existe un tópico con el mismo título y mensaje");
                    }
                }
            }

            var curso = datos.cursoId() != null ?
                    cursoRepository.findById(datos.cursoId()).orElse(null) : null;

            topico.actualizarDatos(datos, curso);
            return ResponseEntity.ok(new DatosDetalleTopico(topico));
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity eliminarTopico(@PathVariable Long id) {
        Optional<Topico> topico = topicoRepository.findById(id);
        if (topico.isPresent()) {
            topicoRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
