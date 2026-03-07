# Sistema de Gestión de Museo - Documentación técnica

## 1. Información General

Este documento describe la arquitectura, patrones de diseño y la implementación del nuevo requerimiento de **baja de obras dañadas** del Sistema de Gestión de Museo.

---

## 2. Arquitectura del Sistema

### 2.1 Patrón de Arquitectura
El sistema sigue el patrón **Arquitectura Multicapa** con separación de responsabilidades:

```
┌─────────────────────────────────────────┐
│           GUI (Presentation)            │
│          MainGUI, ColorConstants        │
└────────────────────┬────────────────────┘
                     │
┌────────────────────▼────────────────────┐
│          SERVICE (Business Logic)        │
│  ArtworkService, RestorationService,   │
│  LoanService, MuseumService, etc.     │
└────────────────────┬────────────────────┘
                     │
┌────────────────────▼────────────────────┐
│          REPOSITORY (Data Access)      │
│  InMemoryArtworkRepository, etc.       │
└────────────────────┬────────────────────┘
                     │
┌────────────────────▼────────────────────┐
│              MODEL (Domain)            │
│  Artwork, Painting, Sculpture,         │
│  User, Museum, Loan, etc.             │
└─────────────────────────────────────────┘
```

### 2.2 Principios SOLID Aplicados

| Principio | Aplicación |
|-----------|------------|
| **S**ingle Responsibility | Cada clase tiene una única responsabilidad. |
| **O**pen/Closed | Los servicios pueden extenderse sin modificar el código existente. |
| **L**iskov Substitution | Las subclases (Painting, Sculpture) pueden替换 a Artwork. |
| **I**nterface Segregation | Interfaces pequeñas y específicas (ArtworkService, RestorationService). |
| **D**ependency Inversion | Depende de abstracciones (interfaces), no de concreciones. |

---

## 3. Nuevo Requerimiento: Baja de Obras Dañadas

### 3.1 Descripción del Flujo

Cuando una obra de arte está dañada y no puede ser reparada mediante restauración, el sistema debe permitir darla de baja permanentemente.

### 3.2 Archivos Modificados

#### A) `model/ArtworkStatus.java`
Se agregó el nuevo estado para obras dadas de baja:

```java
public enum ArtworkStatus {
    EXHIBITED,
    IN_RESTORATION,
    LOANED,
    DADA_DE_BAJA  // NUEVO
}
```

#### B) `service/ArtworkService.java`
Se agregaron dos nuevos métodos en la interfaz:

```java
void bajaArtwork(String id);                              // Dar de baja una obra
List<Artwork> getArtworksDadosDeBaja();                  // Listar obras dadas de baja
```

#### C) `service/ArtworkServiceImpl.java`
Implementación de los métodos:

```java
@Override
public void bajaArtwork(String id) {
    Artwork artwork = findArtworkById(id);
    if (artwork == null) {
        throw new IllegalArgumentException("Obra no encontrada");
    }
    if (artwork.getStatus() == ArtworkStatus.LOANED) {
        throw new IllegalStateException("No se puede dar de baja una obra prestada");
    }
    artwork.setStatus(ArtworkStatus.DADA_DE_BAJA);
    artworkRepository.update(artwork);
}

@Override
public List<Artwork> getArtworksDadosDeBaja() {
    return artworkRepository.findByStatus(ArtworkStatus.DADA_DE_BAJA);
}
```

#### D) `gui/MainGUI.java`

**Panel de Catálogo (showCatalogPanel):**
- Se excluyen las obras con estado DADA_DE_BAJA de la tabla
- Se corrigió el botón Eliminar para obtener el ID completo
- Se agregó el botón "Dar de Baja" (solo para director)

**Panel de Restauraciones (showRestorationPanel):**
- Se excluyen las obras DADA_DE_BAJA de la tabla
- Se agregó el botón "Dar de Baja" para director y chief_restorer
- Flujo: Seleccionar obra → Click en "Dar de Baja" → Confirmación → Cambio de estado

**Panel de Préstamos (showNewLoanDialog):**
- Se excluyen obras prestadas (LOANED) y dadas de baja (DADA_DE_BAJA) del combo

**Nuevo Panel de Bajas (showBajasPanel):**
- Accessible solo para director desde el menú principal
- Muestra tabla con todas las obras dadas de baja

### 3.3 Diagrama de Flujo de la Baja

```
┌──────────────────┐
│  Seleccionar     │
│  obra en tabla   │
└────────┬─────────┘
         │
         ▼
┌──────────────────┐
│  ¿Está prestada? │──Sí──► Mostrar error
└────────┬─────────┘
         │ No
         ▼
┌──────────────────┐
│  Mostrar diálogo │
│  de confirmación │
└────────┬─────────┘
         │
         ▼
┌──────────────────┐
│  ¿Confirmar?     │──No──► Cancelar
└────────┬─────────┘
         │ Sí
         ▼
┌──────────────────┐
│  Cambiar estado │
│  a DADA_DE_BAJA │
└────────┬─────────┘
         │
         ▼
┌──────────────────┐
│  Actualizar UI  │
│  y mostrar éxito│
└──────────────────┘
```

---

## 4. Reglas de Negocio

| Regla | Descripción |
|-------|-------------|
| **Origen** | Solo se puede dar de baja desde el panel de Restauraciones o Catálogo |
| **Disponibilidad** | No se puede dar de baja una obra prestada (LOANED) |
| **Visibilidad** | Las obras dadas de baja no aparecen en catálogos ni préstamos |
| **Acceso** | Solo el DIRECTOR puede ver la lista de bajas y dar de baja desde Catálogo |
| **Acceso** | DIRECTOR y CHIEF_RESTORER pueden dar de baja desde Restauraciones |

---

## 5. Permisos por Rol

| Rol | Ver Catálogo | Agregar | Eliminar | Dar de Baja (Catálogo) | Dar de Baja (Restauración) | Ver Restauraciones | Préstamos | Ver Bajas |
|-----|---------------|---------|----------|------------------------|---------------------------|-------------------|-----------|-----------|
| **DIRECTOR** | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ |
| **CATALOG_MANAGER** | ✓ | ✓ | ✓ | ✗ | ✗ | ✗ | ✗ | ✗ |
| **CHIEF_RESTORER** | ✗ | ✗ | ✗ | ✗ | ✓ | ✓ | ✗ | ✗ |
| **VISITOR** | ✗ | ✗ | ✗ | ✗ | ✗ | ✗ | ✗ | ✗ |

---

## 6. Estructura de Paquetes

```
ejercicio2/
├── model/
│   ├── Artwork.java           (clase abstracta)
│   ├── Painting.java          (hereda de Artwork)
│   ├── Sculpture.java         (hereda de Artwork)
│   ├── OtherObject.java       (hereda de Artwork)
│   ├── User.java
│   ├── Museum.java
│   ├── Room.java
│   ├── Loan.java
│   ├── Restoration.java
│   ├── ArtworkStatus.java     (enum - añadido DADA_DE_BAJA)
│   ├── UserRole.java
│   └── LoanStatus.java
├── repository/
│   ├── ArtworkRepository.java (interfaz)
│   ├── InMemoryArtworkRepository.java
│   ├── UserRepository.java
│   ├── InMemoryUserRepository.java
│   ├── MuseumRepository.java
│   ├── InMemoryMuseumRepository.java
│   ├── LoanRepository.java
│   ├── InMemoryLoanRepository.java
│   ├── RoomRepository.java
│   └── InMemoryRoomRepository.java
├── service/
│   ├── ArtworkService.java    (interfaz - añadidos métodos)
│   ├── ArtworkServiceImpl.java (implementación)
│   ├── RestorationService.java
│   ├── RestorationServiceImpl.java
│   ├── LoanService.java
│   ├── LoanServiceImpl.java
│   ├── MuseumService.java
│   ├── MuseumServiceImpl.java
│   ├── RoomService.java
│   ├── RoomServiceImpl.java
│   ├── ValuationService.java
│   └── ValuationServiceImpl.java
├── security/
│   ├── AuthenticationService.java
│   ├── AuthenticationServiceImpl.java
│   ├── PermissionChecker.java
│   └── PermissionCheckerImpl.java
├── gui/
│   ├── MainGUI.java           (modificado para bajas)
│   └── ColorConstants.java
├── Main.java
└── SOLID_EXPLANATION.md
```

---

## 7. Credenciales de Acceso

| Usuario | Contraseña | Rol |
|---------|------------|-----|
| director | director123 | DIRECTOR |
| restorer | restorer123 | CHIEF_RESTORER |
| catalog | catalog123 | CATALOG_MANAGER |
| visitor | visitor123 | VISITOR |

---

## 8. Tecnologías y Patrones

- **Lenguaje:** Java
- **Interfaz Gráfica:** Swing (Java)
- **Patrón Repository:** Abstracción de acceso a datos
- **Patrón Service:** Lógica de negocio encapsulada
- **Patrón Singleton:** Repositorios en memoria
- **Patrón MVC:** GUI separada del modelo
- **Inyección de Dependencias:** Manual en constructor
