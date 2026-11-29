package vet_pokemon.vet_backend.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import vet_pokemon.vet_backend.model.Categoria;
import vet_pokemon.vet_backend.model.Tipo;
import vet_pokemon.vet_backend.model.Producto;
import vet_pokemon.vet_backend.model.ImagenProducto;

import vet_pokemon.vet_backend.repository.CategoriaRepository;
import vet_pokemon.vet_backend.repository.TipoRepository;
import vet_pokemon.vet_backend.repository.ProductoRepository;

@Component
@Order(2)
@ConditionalOnProperty(
    name = "app.catalogo-inicial.enabled",
    havingValue = "true"
)
public class CatalogoInicial implements CommandLineRunner {

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private TipoRepository tipoRepository;

    @Autowired
    private ProductoRepository productoRepository;

    private static final String URL =
        "https://images.wikidexcdn.net/mwuploads/wikidex/";

    private static final String ITEMS =
        "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/items/";

    @Override
    @Transactional
    public void run(String... args) {

        // CATEGORÍAS

        Categoria pokeballs = obtenerCategoria("Pokeballs");
        Categoria caramelos = obtenerCategoria("Caramelos");
        Categoria piedras = obtenerCategoria("Piedras Evolutivas");
        Categoria bayas = obtenerCategoria("Bayas");
        Categoria pociones = obtenerCategoria("Pociones");

        // TIPOS

        Tipo normal = obtenerTipo("Normal");
        Tipo electrico = obtenerTipo("Eléctrico");
        Tipo planta = obtenerTipo("Planta");
        Tipo agua = obtenerTipo("Agua");
        Tipo fuego = obtenerTipo("Fuego");

        // POKEBALLS

        guardarProducto(
            "Pokeball",
            "Permite capturar Pokémon.",
            200, 30, pokeballs, normal,
            URL + "thumb/0/02/latest/20231226202856/Pok%C3%A9_Ball_%28Ilustraci%C3%B3n%29.png/225px-Pok%C3%A9_Ball_%28Ilustraci%C3%B3n%29.png"
        );

        guardarProducto(
            "Superball",
            "Captura mejor que la pokeball.",
            600, 30, pokeballs, normal,
            URL + "thumb/5/57/latest/20231226203004/Super_Ball_%28Ilustraci%C3%B3n%29.png/225px-Super_Ball_%28Ilustraci%C3%B3n%29.png"
        );

        guardarProducto(
            "Ultraball",
            "Muy buena para capturar Pokémon difíciles.",
            1200, 15, pokeballs, normal,
            URL + "thumb/c/c9/latest/20231226203124/Ultra_Ball_%28Ilustraci%C3%B3n%29.png/225px-Ultra_Ball_%28Ilustraci%C3%B3n%29.png"
        );

        guardarProducto(
            "Masterball",
            "Captura a cualquier Pokémon sin fallar.",
            1000000000, 1, pokeballs, normal,
            URL + "a/a9/latest/20120802225204/Master_Ball_%28Ilustraci%C3%B3n%29.png"
        );

        // CARAMELOS

        guardarProducto(
            "Caramelo XS",
            "Da un poco de experiencia.",
            100, 100, caramelos, normal,
            URL + "d/d2/latest/20230102191804/Caramelo_experiencia_XS_EP.png"
        );

        guardarProducto(
            "Caramelo S",
            "Da algo más de experiencia.",
            250, 80, caramelos, normal,
            URL + "c/c3/latest/20230102191818/Caramelo_experiencia_S_EP.png"
        );

        guardarProducto(
            "Caramelo M",
            "Da bastante experiencia.",
            500, 50, caramelos, normal,
            URL + "a/a5/latest/20230102191835/Caramelo_experiencia_M_EP.png"
        );

        guardarProducto(
            "Caramelo L",
            "Da mucha experiencia.",
            1000, 25, caramelos, normal,
            URL + "5/58/latest/20230102191848/Caramelo_experiencia_L_EP.png"
        );

        // PIEDRAS EVOLUTIVAS

        guardarProducto(
            "Piedra Trueno",
            "Hace evolucionar a Pokémon eléctricos, como Pikachu.",
            2100, 8, piedras, electrico,
            URL + "3/30/latest/20230106130335/Piedra_trueno_EP.png"
        );

        guardarProducto(
            "Piedra Solar",
            "Hace evolucionar a algunos Pokémon, como Gloom.",
            2100, 6, piedras, planta,
            URL + "1/13/latest/20230106130543/Piedra_solar_EP.png"
        );

        guardarProducto(
            "Piedra Lunar",
            "Hace evolucionar a algunos Pokémon, como Clefairy.",
            2100, 7, piedras, normal,
            URL + "4/40/latest/20230106130527/Piedra_lunar_EP.png"
        );

        guardarProducto(
            "Piedra Hoja",
            "Hace evolucionar a Pokémon de planta, como Weepinbell.",
            2100, 9, piedras, planta,
            URL + "8/85/latest/20230106130605/Piedra_hoja_EP.png"
        );

        guardarProducto(
            "Piedra Agua",
            "Hace evolucionar a Pokémon de agua, como Poliwhirl.",
            2100, 5, piedras, agua,
            URL + "1/14/latest/20230106130249/Piedra_agua_EP.png"
        );

        guardarProducto(
            "Piedra Fuego",
            "Hace evolucionar a Pokémon de fuego, como Vulpix.",
            2100, 4, piedras, fuego,
            ITEMS + "fire-stone.png"
        );

        // BAYAS

        guardarProducto(
            "Revivir",
            "Piedra revivir para Pokémon debilitados",
            8990, 40, bayas, fuego,
            ITEMS + "revive.png"
        );

        guardarProducto(
            "Baya Aranja",
            "Baya fresca que recupera energía",
            2990, 100, bayas, planta,
            ITEMS + "oran-berry.png"
        );

        // POCIONES

        guardarProducto(
            "Poción",
            "Spray curativo para Pokémon heridos",
            6990, 25, pociones, electrico,
            ITEMS + "potion.png"
        );

        System.out.println(
            "Catálogo de Huellitas sincronizado correctamente."
        );

    }

    // OBTENER O CREAR CATEGORÍA

    private Categoria obtenerCategoria(String nombre) {

        for (Categoria categoria : categoriaRepository.findAll()) {

            if (categoria.getNombre().equalsIgnoreCase(nombre)) {
                return categoria;
            }
        }

        return categoriaRepository.save(
            new Categoria(null, nombre)
        );
    }

    // OBTENER O CREAR TIPO

    private Tipo obtenerTipo(String nombre) {

        for (Tipo tipo : tipoRepository.findAll()) {

            if (tipo.getNombre().equalsIgnoreCase(nombre)) {
                return tipo;
            }
        }

        return tipoRepository.save(
            new Tipo(null, nombre)
        );
    }

    // GUARDAR O ACTUALIZAR PRODUCTO

    private void guardarProducto(
        String nombre,
        String descripcion,
        Integer precio,
        Integer stock,
        Categoria categoria,
        Tipo tipo,
        String urlImagen
    ) {

        Producto producto = null;

        for (Producto existente : productoRepository.findAll()) {

            if (existente.getNombre().equalsIgnoreCase(nombre)) {
                producto = existente;
                break;
            }
        }

        // Crear solamente si no existe.

        if (producto == null) {

            producto = new Producto();

            producto.setNombre(nombre);
            producto.setDescripcion(descripcion);
            producto.setPrecio(precio);
            producto.setStock(stock);
            producto.setCategoria(categoria);
            producto.setTipo(tipo);

        } else {

            // Restaurar la categoría y tipo originales
            // de los productos afectados anteriormente.

            if (nombre.equalsIgnoreCase("Revivir")
                || nombre.equalsIgnoreCase("Poción")) {

                producto.setCategoria(categoria);
                producto.setTipo(tipo);
            }
        }

        // Crear o actualizar la imagen.

        if (producto.getImagenes().isEmpty()) {

            ImagenProducto imagen = new ImagenProducto();

            imagen.setUrl(urlImagen);
            imagen.setProducto(producto);

            producto.getImagenes().add(imagen);

        } else {

            producto.getImagenes()
                .iterator()
                .next()
                .setUrl(urlImagen);
        }

        productoRepository.save(producto);
    }
}