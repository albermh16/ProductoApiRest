package es.daw.productoapirest.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import es.daw.productoapirest.dto.ProductoDTO;
import es.daw.productoapirest.entity.Fabricante;
import es.daw.productoapirest.entity.Producto;
import es.daw.productoapirest.exception.ProductoNotFoundException;
import es.daw.productoapirest.mapper.ProductoMapper;
import es.daw.productoapirest.repository.FabricanteRepository;
import es.daw.productoapirest.repository.ProductoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository;
    @Mock
    private FabricanteRepository fabricanteRepository;
    @Mock
    private ProductoMapper productoMapper;
    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private ProductoService productoService;

    private Producto producto;
    private ProductoDTO dto;
    private Fabricante fabricante;

    @BeforeEach
    void setUp() {
        fabricante = new Fabricante();
        fabricante.setCodigo(1);
        fabricante.setNombre("Asus");

        producto = new Producto();
        producto.setId(1);
        producto.setCodigo("123A");
        producto.setNombre("Teclado");
        producto.setPrecio(new BigDecimal("129.99"));
        producto.setFabricante(fabricante);

        dto = new ProductoDTO();
        dto.setCodigo("123A");
        dto.setNombre("Teclado");
        dto.setPrecio(new BigDecimal("129.99"));
        dto.setCodigoFabricante(1);
    }

    @Test
    void findAllMapsRepositoryResults() {
        when(productoRepository.findAll()).thenReturn(List.of(producto));
        when(productoMapper.toDtos(List.of(producto))).thenReturn(List.of(dto));

        assertEquals(List.of(dto), productoService.findAll());
    }

    @Test
    void findByCodigoReturnsMappedProduct() {
        when(productoRepository.findByCodigo("123A")).thenReturn(Optional.of(producto));
        when(productoMapper.toDto(producto)).thenReturn(dto);

        assertEquals(Optional.of(dto), productoService.findByCodigo("123A"));
    }

    @Test
    void findByCodigoReturnsEmptyWhenMissing() {
        when(productoRepository.findByCodigo("999Z")).thenReturn(Optional.empty());

        assertTrue(productoService.findByCodigo("999Z").isEmpty());
    }

    @Test
    void createRejectsUnknownManufacturer() {
        when(productoMapper.toEntity(dto)).thenReturn(producto);
        when(fabricanteRepository.findById(99)).thenReturn(Optional.empty());
        dto.setCodigoFabricante(99);

        assertThrows(IllegalArgumentException.class, () -> productoService.create(dto));
        verify(productoRepository, never()).save(any(Producto.class));
    }

    @Test
    void createSavesProductWithManufacturer() {
        when(productoMapper.toEntity(dto)).thenReturn(producto);
        when(fabricanteRepository.findById(1)).thenReturn(Optional.of(fabricante));
        when(productoRepository.save(producto)).thenReturn(producto);
        when(productoMapper.toDto(producto)).thenReturn(dto);

        assertEquals(Optional.of(dto), productoService.create(dto));
        verify(productoRepository).save(producto);
    }

    @Test
    void deleteThrowsWhenProductDoesNotExist() {
        when(productoRepository.findByCodigo("999Z")).thenReturn(Optional.empty());

        assertThrows(ProductoNotFoundException.class, () -> productoService.deleteByCodigo("999Z"));
        verify(productoRepository, never()).delete(any(Producto.class));
    }

    @Test
    void updateThrowsWhenManufacturerDoesNotExist() {
        when(productoRepository.findByCodigo("123A")).thenReturn(Optional.of(producto));
        when(fabricanteRepository.findById(99)).thenReturn(Optional.empty());
        dto.setCodigoFabricante(99);

        assertThrows(IllegalArgumentException.class, () -> productoService.update("123A", dto));
        verify(productoRepository, never()).save(any(Producto.class));
    }

    @Test
    void partialUpdateRejectsFieldsOutsideProductContract() {
        when(productoRepository.findByCodigo("123A")).thenReturn(Optional.of(producto));

        assertThrows(IllegalArgumentException.class,
                () -> productoService.updateParcial("123A", Map.of("id", 900, "nombre", "Intrusión")));
        verify(productoRepository, never()).save(any(Producto.class));
    }

    @Test
    void partialUpdateRejectsInvalidProductCode() {
        when(productoRepository.findByCodigo("123A")).thenReturn(Optional.of(producto));

        assertThrows(IllegalArgumentException.class,
                () -> productoService.updateParcial("123A", Map.of("codigo", "bad")));
        verify(productoRepository, never()).save(any(Producto.class));
    }

    @Test
    void partialDtoUpdateKeepsExistingFieldsWhenRequestOmitsThem() {
        ProductoDTO partial = new ProductoDTO();
        partial.setNombre("Teclado actualizado");
        when(productoRepository.findByCodigo("123A")).thenReturn(Optional.of(producto));
        doAnswer(invocation -> {
            ProductoDTO input = invocation.getArgument(0);
            Producto target = invocation.getArgument(1);
            if (input.getNombre() != null) target.setNombre(input.getNombre());
            if (input.getPrecio() != null) target.setPrecio(input.getPrecio());
            if (input.getCodigo() != null) target.setCodigo(input.getCodigo());
            return null;
        }).when(productoMapper).updateFromDto(partial, producto);
        when(productoRepository.save(producto)).thenReturn(producto);
        when(productoMapper.toDto(producto)).thenReturn(dto);

        productoService.updateParcialdto("123A", partial);

        assertEquals("Teclado actualizado", producto.getNombre());
        assertEquals(new BigDecimal("129.99"), producto.getPrecio());
        assertEquals("123A", producto.getCodigo());
        assertEquals(fabricante, producto.getFabricante());
    }
}
