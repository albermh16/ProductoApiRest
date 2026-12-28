package es.daw.productoapirest.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import es.daw.productoapirest.dto.ProductoDTO;
import es.daw.productoapirest.entity.Fabricante;
import es.daw.productoapirest.entity.Producto;
import es.daw.productoapirest.exception.ProductoNotFoundException;
import es.daw.productoapirest.mapper.ProductoMapper;
import es.daw.productoapirest.repository.FabricanteRepository;
import es.daw.productoapirest.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final FabricanteRepository fabricanteRepository;
    private final ProductoMapper productoMapper;
    private final ObjectMapper objectMapper;

//    @Autowired
//    public ProductoService(ProductoRepository productoRepository, ProductoMapper productoMapper, .....) {
//        this.productoRepository = productoRepository;
//        this.productoMapper = productoMapper;
    //.....
//    }

    @Transactional(readOnly = true)
    public List<ProductoDTO> findAll() {
        List<Producto> productosEntities = productoRepository.findAll();
        return productoMapper.toDtos(productosEntities);
    }

    @Transactional(readOnly = true)
    public Optional<ProductoDTO> findByCodigo(String codigo) {
        // El repository siempre devuelve un optional!!!!
        Optional<Producto> productoEntity = productoRepository.findByCodigo(codigo);

        if (productoEntity.isPresent()) {
            ProductoDTO productoDTO = productoMapper.toDto(productoEntity.get());
            return Optional.of(productoDTO);
        } else {
            return Optional.empty();
        }

    }

    // PENDIENTE!!!
    // ENDPOINT PARA CREAR PRODUCTO CON ID FABRICANTE POR DEFECTO A 1!!!
    @Transactional
    public Optional<ProductoDTO> create(ProductoDTO productoDTO) {

        // Convertir DTO a entidad JPA
        Producto prodEntity = productoMapper.toEntity(productoDTO);

        // Asignar el fabricante al producto. Por defecto asignamos el fabricante con código 1
        // Para ello, necesito obtener el entity fabricante para asignarlo al entity producto
        //Optional<Fabricante> fabricanteOpt = fabricanteRepository.findById(1);
        Optional<Fabricante> fabricanteOpt = fabricanteRepository.findById(productoDTO.getCodigoFabricante());

        if (fabricanteOpt.isPresent()) {
            prodEntity.setFabricante(fabricanteOpt.get());
        } else {
            throw new IllegalArgumentException(
                    "Fabricante no encontrado con id: " + productoDTO.getCodigoFabricante());
        }

        // Guardar el nuevo producto
        Producto productoGuardado = productoRepository.save(prodEntity);

        return Optional.of(productoMapper.toDto(productoGuardado));


    }

    @Transactional
    public void deleteByCodigo(String codigo){
    //public boolean deleteByCodigo(String codigo){
//        Optional<Producto> productoEntity = productoRepository.findByCodigo(codigo);
//        if (productoEntity.isPresent()){
//            //productoRepository.delete(productoEntity.get()); //borrar por entity completo
//            productoRepository.deleteById(productoEntity.get().getId());
//            // devolver un 204
//            return true;
//        }
//
//        //throw new ProductoNotFoundException("Producto con codigo "+codigo+" no encontrado")
//
//
//        // PENDIENTE!!! Lanzar excepción propia ProductoNotFoundException
//        // El mensaje: El producto con código XXX no existe en la BD
//        return false; // devolver un 404

        // Devuelve el valor si está presente o lanza una excepción en caso contrario
        Producto producto = productoRepository.findByCodigo(codigo)
                .orElseThrow( () -> new ProductoNotFoundException("Producto con codigo "+codigo+" no encontrado"));

        productoRepository.delete(producto);
        //productoRepository.deleteById(producto.getId());

    }


    @Transactional
    public Optional<ProductoDTO> update(String codigo, ProductoDTO productoDTO) {
    //public void update(String codigo, ProductoDTO productoDTO) {

        Producto producto = productoRepository.findByCodigo(codigo)
                .orElseThrow(() -> new ProductoNotFoundException("Producto con codigo "+codigo+" no encontrado"));

        producto.setNombre(productoDTO.getNombre());
        producto.setPrecio(productoDTO.getPrecio());
        producto.setCodigo(productoDTO.getCodigo());

        // asignar el fabricante..
        Optional<Fabricante> fabricanteOpt = fabricanteRepository.findById(productoDTO.getCodigoFabricante());
        Fabricante fabricante = fabricanteOpt.orElseThrow(() ->
                new IllegalArgumentException("Fabricante no encontrado con id: " + productoDTO.getCodigoFabricante()));
        producto.setFabricante(fabricante);

        Producto productoSalvado = productoRepository.save(producto);

        return Optional.of(productoMapper.toDto(productoSalvado));


    }


    /**
     *
     * @param codigo
     * @param camposActualizados
     * @return
     */
    @Transactional
    public Optional<ProductoDTO> updateParcial(String codigo, Map<String, Object> camposActualizados) {
        Producto producto = productoRepository.findByCodigo(codigo)
                .orElseThrow(() -> new ProductoNotFoundException("Producto con codigo " + codigo + " no encontrado"));

        if (camposActualizados == null || camposActualizados.isEmpty()) {
            throw new IllegalArgumentException("Debes indicar al menos un campo para actualizar.");
        }

        for (String field : camposActualizados.keySet()) {
            if (!List.of("nombre", "precio", "codigo", "codigoFabricante").contains(field)) {
                throw new IllegalArgumentException("Campo no válido: " + field);
            }
        }

        if (camposActualizados.containsKey("nombre")) {
            Object value = camposActualizados.get("nombre");
            if (!(value instanceof String nombre) || nombre.isBlank()) {
                throw new IllegalArgumentException("El nombre no puede estar vacío.");
            }
            producto.setNombre(nombre);
        }

        if (camposActualizados.containsKey("precio")) {
            java.math.BigDecimal precio = objectMapper.convertValue(camposActualizados.get("precio"), java.math.BigDecimal.class);
            if (precio == null || precio.compareTo(new java.math.BigDecimal("100.00")) < 0) {
                throw new IllegalArgumentException("El precio debe ser igual o superior a 100.");
            }
            producto.setPrecio(precio);
        }

        if (camposActualizados.containsKey("codigo")) {
            Object value = camposActualizados.get("codigo");
            if (!(value instanceof String code) || !code.matches("^[0-9]{3}[A-Z]$")) {
                throw new IllegalArgumentException("El código debe tener 3 dígitos y una letra mayúscula.");
            }
            producto.setCodigo(code);
        }

        if (camposActualizados.containsKey("codigoFabricante")) {
            Integer idFabricante = objectMapper.convertValue(camposActualizados.get("codigoFabricante"), Integer.class);
            if (idFabricante == null) {
                throw new IllegalArgumentException("El código del fabricante es obligatorio.");
            }
            Fabricante fabricante = fabricanteRepository.findById(idFabricante)
                    .orElseThrow(() -> new IllegalArgumentException("Fabricante no encontrado con id: " + idFabricante));
            producto.setFabricante(fabricante);
        }

        Producto saved = productoRepository.save(producto);
        return Optional.of(productoMapper.toDto(saved));
    }

    @Transactional
    public Optional<ProductoDTO> updateParcialdto(String codigo, ProductoDTO productoDTO) {
        Producto producto = productoRepository.findByCodigo(codigo)
                .orElseThrow(() -> new ProductoNotFoundException("Producto con codigo " + codigo + " no encontrado"));

        if (productoDTO.getNombre() != null && productoDTO.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío.");
        }
        if (productoDTO.getPrecio() != null
                && productoDTO.getPrecio().compareTo(new java.math.BigDecimal("100.00")) < 0) {
            throw new IllegalArgumentException("El precio debe ser igual o superior a 100.");
        }
        if (productoDTO.getCodigo() != null && !productoDTO.getCodigo().matches("^[0-9]{3}[A-Z]$")) {
            throw new IllegalArgumentException("El código debe tener 3 dígitos y una letra mayúscula.");
        }

        productoMapper.updateFromDto(productoDTO, producto);

        if (productoDTO.getCodigoFabricante() != null) {
            Fabricante fabricante = fabricanteRepository.findById(productoDTO.getCodigoFabricante())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Fabricante no encontrado con id: " + productoDTO.getCodigoFabricante()));
            producto.setFabricante(fabricante);
        }

        Producto productoSalvado = productoRepository.save(producto);
        return Optional.of(productoMapper.toDto(productoSalvado));
    }
}
