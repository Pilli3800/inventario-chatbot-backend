package com.pilli3800.inventario.validator;

import com.pilli3800.inventario.data.dto.request.ItemCreateRequest;
import com.pilli3800.inventario.data.models.enums.TipoItem;
import com.pilli3800.inventario.exception.ValidationException;
import com.pilli3800.inventario.repository.ItemRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ItemValidatorTest {

    @Mock
    private ItemRepository itemRepository;

    @InjectMocks
    private ItemValidator itemValidator;

    @Test
    void debeAceptarItemValido() {
        when(itemRepository.existsByCodigoItem("ITEM01")).thenReturn(false);

        itemValidator.validate(new ItemCreateRequest(
                TipoItem.MATERIAL,
                "Martillo",
                "Desc",
                "item 01",
                1L,
                "Obs"
        ));
    }

    @Test
    void debeRechazarItemInvalido() {
        when(itemRepository.existsByCodigoItem("ITEM01")).thenReturn(true);
        ItemCreateRequest request = new ItemCreateRequest(
                null,
                "",
                "Desc",
                "item 01",
                0L,
                "Obs"
        );

        ValidationException exception = assertThrows(ValidationException.class, () -> itemValidator.validate(request));

        assertEquals(
                java.util.List.of(
                        "El código de item ya existe",
                        "El tipo de item es obligatorio",
                        "El nombreServicio del item es obligatorio",
                        "El stock minimo del item debe ser mayor que 0"
                ),
                exception.getErrors()
        );
    }
}
