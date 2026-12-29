import com.capacitacion.ecommerce.dto.ProductRequestDto;
import com.capacitacion.ecommerce.dto.ProductResponseDto;
import com.capacitacion.ecommerce.dto.ProductStockUpdateDto;
import com.capacitacion.ecommerce.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public ResponseEntity<Page<ProductResponseDto>> getAll(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            Pageable pageable) {
        return ResponseEntity.ok(productService.findAll(category, minPrice, maxPrice, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.findById(id));
    }

    @GetMapping("/search")
    public ResponseEntity<List<ProductResponseDto>> searchByName(@RequestParam String name) {
        return ResponseEntity.ok(productService.searchByName(name));
    }

    @GetMapping("/search-query")
    public ResponseEntity<List<ProductResponseDto>> searchByNameQuery(@RequestParam String name) {
        return ResponseEntity.ok(productService.searchByNameQuery(name));
    }

    @GetMapping("/category")
    public ResponseEntity<List<ProductResponseDto>> getByCategory(@RequestParam String category) {
        return ResponseEntity.ok(productService.findByCategory(category));
    }

    @GetMapping("/price-range")
    public ResponseEntity<List<ProductResponseDto>> getByPriceRange(
            @RequestParam BigDecimal min,
            @RequestParam BigDecimal max) {
        return ResponseEntity.ok(productService.findByPriceRange(min, max));
    }

    @GetMapping("/top-by-category")
    public ResponseEntity<List<ProductResponseDto>> getTopByCategory(@RequestParam String category) {
        return ResponseEntity.ok(productService.findTopByCategoryOrderByPriceDesc(category));
    }

    @GetMapping("/like")
    public ResponseEntity<List<ProductResponseDto>> searchByPattern(@RequestParam String pattern) {
        return ResponseEntity.ok(productService.searchByPattern(pattern));
    }

    @GetMapping("/count")
    public ResponseEntity<Long> countByCategory(@RequestParam String category) {
        return ResponseEntity.ok(productService.countByCategory(category));
    }

    @PostMapping
    public ResponseEntity<ProductResponseDto> create(@Valid @RequestBody ProductRequestDto dto) {
        ProductResponseDto created = productService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PatchMapping("/{id}/stock")
    public ResponseEntity<ProductResponseDto> updateStock(
            @PathVariable Long id,
            @Valid @RequestBody ProductStockUpdateDto dto) {
        ProductResponseDto updated = productService.addStock(id, dto.getQuantity());
        return ResponseEntity.ok(updated);
    }
}