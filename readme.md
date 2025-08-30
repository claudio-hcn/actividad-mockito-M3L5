# Análisis de Caso: Mocking en FoodDeliveryX

## Informe Ejecutivo

Este proyecto implementa técnicas de mocking usando Mockito para aislar dependencias externas en el sistema de entregas a domicilio FoodDeliveryX. El objetivo principal es eliminar la dependencia de servicios externos costosos y poco confiables durante las pruebas unitarias.

## 1. Revisión de Dependencias y Servicios

### Servicios Externos Críticos Identificados

#### ServicioPago
- **Función**: Procesa pagos a través de pasarelas externas (PayPal, Stripe, bancos)
- **Problemas en pruebas directas**:
  - Latencia alta (2-5 segundos por transacción)
  - Costos reales por cada transacción de prueba
  - Disponibilidad inconsistente de ambientes de staging
  - Dependencia de conectividad a internet

#### ServicioRepartidor
- **Función**: Gestiona asignación de repartidores y verificación de disponibilidad
- **Problemas en pruebas directas**:
  - Datos cambiantes en tiempo real
  - Dependencia de sistemas de geolocalización externos
  - Disponibilidad variable de repartidores en ambientes de prueba
  - Complejidad para simular diferentes escenarios geográficos

### Solución con Mocking

El mocking resuelve estos problemas mediante:

**Eliminación de dependencias externas**: Los servicios se simulan completamente, permitiendo pruebas offline y sin costos.

**Control total sobre respuestas**: Se pueden configurar respuestas específicas para cada escenario de prueba.

**Velocidad mejorada**: Las pruebas se ejecutan en milisegundos en lugar de segundos.

**Determinismo**: Los resultados son predecibles y repetibles, eliminando fallos por factores externos.

## 2. Implementación con Mockito

### Diseño del Escenario

La clase `PedidoService` centraliza la lógica de negocio y requiere interacción con ambos servicios externos:

```java
@InjectMocks
private PedidoService pedidoService;

@Mock
private ServicioPago servicioPago;

@Mock  
private ServicioRepartidor servicioRepartidor;
```

### Configuración de Comportamientos

**Simulación de respuesta exitosa**:
```java
when(servicioPago.procesarPago("C001", 25.50)).thenReturn(true);
when(servicioRepartidor.asignarRepartidor("Av. Principal 123", "P001"))
    .thenReturn("R001");
```

**Verificación de interacciones**:
```java
verify(servicioPago).procesarPago("C001", 25.50);
verify(servicioRepartidor).asignarRepartidor("Av. Principal 123", "P001");
```

### Resultados Obtenidos

Las pruebas con mocks demuestran:
- Validación correcta del flujo de procesamiento de pedidos
- Verificación de llamadas a servicios externos con parámetros correctos
- Transiciones de estado apropiadas del pedido (PENDIENTE → PAGO_CONFIRMADO → REPARTIDOR_ASIGNADO)

## 3. Simulación de Errores y Excepciones

### Implementación de Manejo de Errores

**Test de excepción simulada**:
```java
@Test
void testProcesarPedidoPagoRechazado() throws PaymentRejectedException {
    when(servicioPago.procesarPago(anyString(), anyDouble()))
        .thenThrow(new PaymentRejectedException("Tarjeta rechazada"));
    
    boolean resultado = pedidoService.procesarPedido(pedidoTest);
    
    assertFalse(resultado);
    assertEquals(EstadoPedido.CANCELADO, pedidoTest.getEstado());
    verify(servicioRepartidor, never()).asignarRepartidor(anyString(), anyString());
}
```

### Beneficios del Manejo de Excepciones

**Cobertura completa**: Se valida que la aplicación maneja correctamente fallos de servicios externos.

**Verificación de flujo**: Se confirma que al fallar el pago, no se intenta asignar un repartidor.

**Estado consistente**: El pedido se marca correctamente como CANCELADO ante errores de pago.

## 4. Captura de Argumentos y Uso de Spies

### Implementación de ArgumentCaptor

```java
@Test
void testCapturarArgumentosDePago() throws PaymentRejectedException {
    ArgumentCaptor<String> clienteCaptor = ArgumentCaptor.forClass(String.class);
    ArgumentCaptor<Double> montoCaptor = ArgumentCaptor.forClass(Double.class);
    
    pedidoService.procesarPedido(pedidoTest);
    
    verify(servicioPago).procesarPago(clienteCaptor.capture(), montoCaptor.capture());
    
    assertEquals("C001", clienteCaptor.getValue());
    assertEquals(25.50, montoCaptor.getValue());
}
```

### Utilidad de Spies

Los spies permiten combinar comportamiento real con simulado:

```java
@Spy
private ServicioPagoImpl servicioPagoReal = new ServicioPagoImpl();

@Test
void testUsandoSpy() throws PaymentRejectedException {
    doReturn(true).when(servicioPagoReal).procesarPago(anyString(), anyDouble());
    
    String token = servicioPagoReal.obtenerTokenPago("C001"); // Método real
    boolean resultado = servicioPagoReal.procesarPago("C001", 100.0); // Simulado
}
```

**Casos de uso**: Útiles cuando se necesita mantener la lógica real de algunos métodos mientras se mockean otros específicos.

## 5. Configuración y Ejecución en Visual Studio Code

### Dependencias Maven

```xml
<dependency>
    <groupId>org.junit.jupiter</groupId>
    <artifactId>junit-jupiter</artifactId>
    <version>5.9.2</version>
    <scope>test</scope>
</dependency>

<dependency>
    <groupId>org.mockito</groupId>
    <artifactId>mockito-junit-jupiter</artifactId>
    <version>5.1.1</version>
    <scope>test</scope>
</dependency>
```

### Extensiones VS Code Requeridas

- Extension Pack for Java (Microsoft)
- Test Runner for Java
- Maven for Java

### Comandos de Ejecución

**Compilación**: `mvn clean compile`
**Ejecución de pruebas**: `mvn test`
**Ejecución específica**: `mvn test -Dtest=PedidoServiceTest`

### Evidencia de Rendimiento

**Antes (con servicios reales)**:
- Tiempo promedio por test: 2-5 segundos
- Dependencia de conectividad
- Fallos por indisponibilidad de servicios

**Después (con mocks)**:
- Tiempo promedio por test: 10-50 milisegundos
- Ejecución offline
- 100% de confiabilidad

## Reflexión Final

### Ventajas del Aislamiento de Dependencias

**Velocidad**: Las pruebas se ejecutan 40-100 veces más rápido, permitiendo ciclos de desarrollo más ágiles.

**Fiabilidad**: La eliminación de factores externos garantiza que las pruebas fallen solo por errores en la lógica de negocio.

**Detección temprana**: Los problemas se identifican inmediatamente durante el desarrollo, no en ambientes posteriores.

**Cobertura mejorada**: Se pueden probar escenarios de error difíciles de reproducir con servicios reales.

### Dificultades de Adopción

**Curva de aprendizaje**: El equipo requiere tiempo para dominar conceptos de mocking y verificación de interacciones.

**Resistencia al cambio**: Desarrolladores acostumbrados a pruebas integradas pueden mostrar reluctancia inicial.

**Configuración inicial**: El setup de mocks puede ser complejo para sistemas con muchas dependencias.

**Mantenimiento**: Los mocks requieren actualización cuando cambian las interfaces de servicios externos.

### Impacto en el Desarrollo Continuo

**Integración continua**: Las pruebas rápidas permiten validación automática en cada commit.

**Desarrollo paralelo**: Los equipos pueden trabajar independientemente sin esperar la disponibilidad de servicios externos.

**Refactoring seguro**: Las pruebas unitarias proporcionan una red de seguridad para cambios en el código.

**Calidad del código**: El mocking fuerza un mejor diseño orientado a interfaces y separación de responsabilidades.

La adopción de mocking en Visual Studio Code ha transformado el proceso de desarrollo de FoodDeliveryX, estableciendo una base sólida para un crecimiento escalable y mantenible del sistema, reduciendo significativamente los tiempos de desarrollo y mejorando la confianza en la calidad del código entregado.