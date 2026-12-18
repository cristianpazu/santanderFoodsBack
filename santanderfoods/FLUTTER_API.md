# API de Santander Foods para Flutter

Guía de integración del backend Spring Boot. El servidor usa el puerto `8080` por defecto.

## URL base

Usa la dirección del computador donde corre Spring Boot:

| Entorno Flutter | URL base de desarrollo |
|---|---|
| Emulador Android | `http://10.0.2.2:8080` |
| Celular Android/iPhone en la misma Wi-Fi | `http://192.168.1.132:8080` (reemplaza por la IP local actual del computador) |
| Simulador iOS | `http://localhost:8080` |

En un dispositivo físico, el celular y el computador deben estar en la misma red. Para HTTP local en Android, el proyecto Flutter debe permitir tráfico cleartext en desarrollo. En producción se debe usar HTTPS.

## Autenticación

### Iniciar sesión

`POST /autenticacion/login` es público.

```json
{
  "user": "ana.central",
  "password": "contraseña"
}
```

La propiedad del login se llama `user` (no `username`). La respuesta incluye:

```json
{
  "token": "<jwt>",
  "idUsuario": 12,
  "nombre": "Ana Pérez",
  "user": "ana.central",
  "rol": "ADMIN_RESTAURANTE",
  "restauranteId": 4
}
```

Guarda `token` en `SharedPreferences` bajo la clave `auth_token`. En cada ruta protegida envía:

```http
Authorization: Bearer <jwt>
```

Ejemplo con `package:http`:

```dart
final response = await http.get(
  Uri.parse('$baseUrl/producto/listar/productos/4'),
  headers: {
    'Authorization': 'Bearer $token',
    'Accept': 'application/json',
  },
);
```

Si el servidor responde `401`, el token falta, no es válido o expiró; borra el token guardado y pide iniciar sesión de nuevo. El formato de error es `{"mensaje":"..."}`.

### Cerrar sesión

`POST /autenticacion/logout` requiere el token actual y devuelve `{"mensaje":"Sesión cerrada correctamente"}`. Como la autenticación usa JWT sin sesión de servidor, Flutter debe borrar el token local para cerrar la sesión en ese dispositivo. El backend no mantiene una lista de revocación: una copia del token seguirá siendo válida hasta que expire.

```dart
Future<void> cerrarSesion(String baseUrl) async {
  final prefs = await SharedPreferences.getInstance();
  final token = prefs.getString('auth_token');

  try {
    if (token != null && token.isNotEmpty) {
      await http.post(
        Uri.parse('$baseUrl/autenticacion/logout'),
        headers: {'Authorization': 'Bearer $token'},
      );
    }
  } catch (_) {
    // La salida local debe funcionar aunque no haya conexión con el servidor.
  } finally {
    await prefs.remove('auth_token');
  }
}
```

### Expiración del token

El token vence **24 horas después de iniciar sesión** (`jwt.expiration=86400000`). Al llamar a una ruta protegida con un token vencido, el backend responde `401`:

```json
{
  "mensaje": "El token ha expirado"
}
```

Cuando Flutter reciba ese mensaje, debe borrar `auth_token`, mostrar el aviso y volver a la pantalla de login. La expiración solo se detecta cuando se hace una petición al backend; el token no puede cerrar la app o mostrar un mensaje por sí solo mientras el usuario no realiza una petición.

## Restaurantes

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| `GET` | `/admin/restaurantes` | JWT `ADMIN_PLATAFORMA` | Lista todos, incluidos inactivos |
| `GET` | `/restaurantes/listar/restaurantes` | Público | Lista restaurantes |
| `GET` | `/restaurantes/consultar/restaurantes/{id}` | Público | Restaurante con menús, submenús y productos activos |
| `GET` | `/restaurantes/consultar/restaurantesInformacion/{id}` | JWT | Datos básicos del restaurante |
| `POST` | `/admin/restaurantes/registrar` | JWT `ADMIN_PLATAFORMA` | Registra restaurante y su usuario administrador |
| `PATCH` | `/restaurantes/{id}/activar` | JWT `ADMIN_PLATAFORMA` | Reactiva un restaurante |
| `PATCH` | `/restaurantes/{id}/inactivar` | JWT `ADMIN_PLATAFORMA` | Inactiva un restaurante |

El listado público excluye restaurantes inactivos. En el panel administrativo usa `GET /admin/restaurantes`, que devuelve activos e inactivos para poder seleccionarlos y reactivarlos.

Para reactivar, Flutter envía `PATCH /restaurantes/{id}/activar` con el JWT de `ADMIN_PLATAFORMA` y sin cuerpo. La respuesta incluye el restaurante con `activo: true`.

Para inactivarlo, Flutter envía `PATCH /restaurantes/{id}/inactivar` con el JWT de `ADMIN_PLATAFORMA` y sin cuerpo. El listado público no necesita JWT, pero esta acción sí: Flutter debe adjuntar el token a esta petición también.

```dart
Future<void> inactivarRestaurante(String baseUrl, int idRestaurante) async {
  final prefs = await SharedPreferences.getInstance();
  final token = prefs.getString('auth_token');
  if (token == null || token.isEmpty) {
    throw Exception('Inicia sesión como administrador de plataforma');
  }

  final response = await http.patch(
    Uri.parse('$baseUrl/restaurantes/$idRestaurante/inactivar'),
    headers: {
      'Authorization': 'Bearer $token',
      'Accept': 'application/json',
    },
  );

  if (response.statusCode != 200) {
    throw Exception('No se pudo inactivar el restaurante: ${response.body}');
  }
}
```

La respuesta incluye el restaurante con `activo: false`. Los restaurantes inactivos dejan de aparecer en el listado público, no se pueden consultar por detalle público, sus administradores no pueden usar sus JWT y no se aceptan pedidos para ellos.

### Flujo administrativo: dar de alta un restaurante

Este flujo lo ejecuta el usuario supremo (`ADMIN_PLATAFORMA`) desde el panel administrativo. El formulario recoge los datos del restaurante y las credenciales iniciales de su administrador. El backend recibe todo en una sola petición, crea el restaurante y el usuario asociado dentro de una transacción, asigna el rol `ADMIN_RESTAURANTE` y cifra la contraseña con BCrypt. También guarda `fechaCreacion` automáticamente en UTC en la base de datos; Flutter no debe enviarla y no se incluye en esta respuesta.

Componentes del backend que implementan esta operación:

- DTO de entrada: `RegistroRestauranteRequestDTO`.
- Controller: `AdminRestauranteController`.
- Servicio transaccional: `AdminRestauranteService`.
- Repositorios utilizados: `RestauranteRepository`, `UsuarioRepository` y `RolRepository`.
- DTO de salida: `RegistroRestauranteResponseDTO`.

La petición requiere el JWT del administrador de plataforma en `Authorization: Bearer <jwt>`:

```http
POST /admin/restaurantes/registrar
Content-Type: application/json
Authorization: Bearer <jwt-admin-plataforma>
```

```json
{
  "nombreRestaurante": "Restaurante Central",
  "direccion": "Calle 10 # 5-20",
  "descripcion": "Comida típica",
  "telefono": "3001234567",
  "nombreAdministrador": "Ana Pérez",
  "username": "ana.central",
  "password": "contraseña-inicial"
}
```

Flutter debe enviar una sola petición para ambos registros:

```dart
Future<Map<String, dynamic>> registrarRestaurante({
  required String baseUrl,
  required String token,
  required String nombreRestaurante,
  required String direccion,
  required String descripcion,
  required String telefono,
  required String nombreAdministrador,
  required String username,
  required String password,
}) async {
  final response = await http.post(
    Uri.parse('$baseUrl/admin/restaurantes/registrar'),
    headers: {
      'Authorization': 'Bearer $token',
      'Content-Type': 'application/json',
      'Accept': 'application/json',
    },
    body: jsonEncode({
      'nombreRestaurante': nombreRestaurante,
      'direccion': direccion,
      'descripcion': descripcion,
      'telefono': telefono,
      'nombreAdministrador': nombreAdministrador,
      'username': username,
      'password': password,
    }),
  );

  final body = response.body.isNotEmpty ? jsonDecode(response.body) : null;
  if (response.statusCode == 201) {
    return Map<String, dynamic>.from(body);
  }

  final mensaje = body is Map ? (body['message'] ?? body['mensaje']) : null;
  throw Exception(mensaje ?? 'Error HTTP ${response.statusCode} al registrar el restaurante');
}
```

Importaciones usadas por el ejemplo:

```dart
import 'dart:convert';
import 'package:http/http.dart' as http;
```

Respuesta exitosa (`201 Created`):

```json
{
  "idRestaurante": 8,
  "nombreRestaurante": "Restaurante Central",
  "idAdministrador": 15,
  "nombreAdministrador": "Ana Pérez",
  "username": "ana.central",
  "rol": "ADMIN_RESTAURANTE"
}
```

La respuesta no incluye la contraseña. Guarda los IDs si el panel necesita mostrar el registro recién creado. El nuevo administrador puede iniciar sesión luego en `POST /autenticacion/login` enviando `{ "user": "ana.central", "password": "contraseña-inicial" }`.

Errores esperados: `400` si faltan datos requeridos; `401` si el token falta, expiró o no es válido; `403` si el usuario autenticado no tiene `ADMIN_PLATAFORMA`; `409` si el username ya está registrado. Los errores de validación y username duplicado usan un JSON con `status` y `message`; los errores JWT usan `mensaje`. Para `403`, muestra un mensaje genérico si el servidor no devuelve cuerpo.

La respuesta de restaurante completo tiene `idRestaurante`, `nombre`, `direccion`, `descripcion`, `telefono`, `activo` y `menus`. Si el restaurante no tiene menús, el backend devuelve `404` con `{"status":404,"message":"No tiene menus"}`.

Cada elemento de `menus` contiene `idMenu`, `nombreMenu`, `activo` y `submenus`. Cada submenú contiene `idSubmenu`, `nombre`, `activo` y `productos`; cada producto contiene `id`, `nombre`, `descripcion`, `precio` y `activo`.

Hay una ruta heredada `POST /restaurantes/registrar/restaurantes` que crea solo el restaurante y requiere rol `ADMIN_PLATAFORMA`. Para incorporar un restaurante nuevo desde el flujo administrativo, usa `/admin/restaurantes/registrar`.

La ruta `PUT /restaurantes/actualizar/restaurantes` también está incompleta: el controlador espera un `PathVariable` que no está declarado en la ruta.

## Menús

| Método | Ruta | Acceso |
|---|---|---|
| `POST` | `/menu/registrar/menu` | JWT |
| `GET` | `/menu/listar/menu` | JWT |

Registro:

```json
{
  "idRestaurante": 4,
  "nombreMenu": "Almuerzos",
  "activo": true
}
```

La respuesta contiene `idMenu`, `nombreMenu`, `activo` e `idRestaurante`.

Si aún no hay menús, el servicio actual devuelve un error en vez de una lista vacía.

La ruta `PUT /menu/actualizar/menu` está incompleta en el backend: el controlador requiere `idRestaurante` como `PathVariable`, pero la ruta no incluye ese parámetro. No la integres hasta corregirla.

## Submenús

| Método | Ruta | Acceso |
|---|---|---|
| `POST` | `/submenu/registrar/submenu` | JWT |
| `GET` | `/submenu/listar/submenus` | JWT |

Registro:

```json
{
  "nombre": "Bebidas",
  "activo": true,
  "menuId": 2
}
```

La respuesta usa el nombre de propiedad `idSubmen` (así está definido actualmente en el DTO), además de `nombre`, `activo` y `menuId`.

`GET /submenu/traer/submenus` está incompleto y devuelve `null`; usa `/submenu/listar/submenus`.
Si no hay submenús, el listado actual también devuelve un error en vez de `[]`.

## Productos

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| `GET` | `/producto/listar/productos/{idRestaurante}` | JWT | Lista productos del restaurante |
| `GET` | `/producto/consultar/producto/{idProducto}` | JWT | Consulta un producto |
| `POST` | `/producto/registrar/productos` | JWT | Registra producto |

Registro:

```json
{
  "nombre": "Limonada",
  "descripcion": "Limonada natural",
  "precio": 6000,
  "activo": true,
  "idSubMenu": 2
}
```

La respuesta de producto puede incluir `id`, `nombre`, `descripcion`, `precio`, `activo`, `idSubmenu`, `idMenu` e `idRestaurante`.
Si el restaurante no tiene productos, el listado actual devuelve un error en vez de `[]`.

## Pedidos

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| `POST` | `/pedidos/registrar` | Público | Registra un pedido de cliente |
| `GET` | `/pedidos/consultar/pedido` | JWT | Lista pedidos del día |

Registro:

```json
{
  "restauranteId": 4,
  "nombreCliente": "Carlos",
  "telefonoCliente": "3001234567",
  "direccionEntrega": "Calle 8 # 3-15",
  "metodoPago": "EFECTIVO",
  "items": [
    { "productoId": 7, "cantidad": 2 },
    { "productoId": 9, "cantidad": 1 }
  ]
}
```

El backend calcula precios y total con los productos guardados. La respuesta actual del `POST` es la entidad `Pedidos` y puede tener una estructura distinta a la lista de pedidos de hoy.

## Ventas

`GET /venta/ventaHoy` requiere JWT y devuelve un objeto con `pedidosHoy`, `totalVendido` y `productosVendidos`.

## Permisos y roles

Todas estas rutas requieren JWT con rol `ADMIN_PLATAFORMA`. Confirma que el campo `rol` de la respuesta de login sea `ADMIN_PLATAFORMA`; un usuario `ADMIN_RESTAURANTE` no puede administrar permisos.
Al iniciar la aplicación, el backend asigna automáticamente al rol `ADMIN_PLATAFORMA` todos los permisos activos del catálogo, incluidas las nuevas asignaciones creadas desde el inicializador.

| Método | Ruta | Uso |
|---|---|---|
| `GET` | `/permisos/modulos` | Lista módulos |
| `GET` | `/permisos/modulos/{idModulo}/permisos` | Lista permisos del módulo |
| `GET` | `/permisos/roles` | Lista roles |
| `GET` | `/permisos/roles/{idRol}/permisos` | Consulta asignaciones del rol |
| `PUT` | `/permisos/roles/{idRol}/permisos` | Reemplaza las asignaciones |
| `POST` | `/permisos/roles/{idRol}/permisos/{idPermiso}` | Asigna un permiso |
| `DELETE` | `/permisos/roles/{idRol}/permisos/{idPermiso}` | Quita un permiso |

### Permisos por restaurante

El rol que aparece en la lista pertenece al administrador asociado al restaurante. Usa estas rutas para dar permisos solo al restaurante seleccionado; estas asignaciones no cambian los permisos de otros restaurantes con el mismo rol. Para armar la pantalla, Flutter puede cargar `/permisos/modulos` y sus permisos, cargar `/permisos/restaurantes`, y marcar como seleccionados los IDs que vienen en `permisos` del restaurante elegido.

| Método | Ruta | Uso |
|---|---|---|
| `GET` | `/permisos/restaurantes` | Lista restaurantes con administrador, rol y permisos asignados |
| `GET` | `/permisos/restaurantes/{idRestaurante}/permisos` | Consulta una asignación de restaurante |
| `PUT` | `/permisos/restaurantes/{idRestaurante}/permisos` | Reemplaza los permisos del restaurante |

`GET /permisos/restaurantes` devuelve una lista de objetos como este; el `GET` de un restaurante devuelve un objeto individual:

```json
{
  "idRestaurante": 4,
  "nombreRestaurante": "Restaurante Central",
  "idAdministrador": 12,
  "nombreAdministrador": "Ana Pérez",
  "usernameAdministrador": "ana.central",
  "rol": "ADMIN_RESTAURANTE",
  "permisos": [
    {
      "idPermiso": 1,
      "nombre": "PRODUCTOS_CONSULTAR",
      "descripcion": "Permiso para consultar en PRODUCTOS",
      "activo": true,
      "idModulo": 1,
      "nombreModulo": "PRODUCTOS"
    }
  ]
}
```

Para guardar la selección de permisos de un restaurante, envía todos los IDs que deben quedar asignados:

```http
PUT /permisos/restaurantes/4/permisos
Authorization: Bearer <jwt-admin-plataforma>
Content-Type: application/json
```

```json
{
  "permisosIds": [1, 2, 5]
}
```

Enviar `"permisosIds": []` quita todos los permisos específicos de ese restaurante. El administrador del restaurante recibe sus permisos específicos más cualquier permiso global que tenga su rol. Los permisos se cargan desde la base al procesar las peticiones, por lo que un cambio no requiere volver a iniciar sesión.

Los permisos tienen nombres como `PRODUCTOS_CONSULTAR`, `PRODUCTOS_CREAR`, `MENUS_EDITAR` y `PEDIDOS_CONSULTAR`. Las rutas de productos, menú/submenú, consulta de pedidos y ventas comprueban la autoridad asociada. Si el usuario tiene JWT válido pero le falta el permiso, la petición devuelve `403`.

El `PUT` recibe:

```json
{
  "permisosIds": [1, 2, 5]
}
```

Enviar `"permisosIds": []` quita todas las asignaciones del rol.

## Usuarios y empleados del restaurante

Un usuario con rol `ADMIN_RESTAURANTE` puede consultar los usuarios vinculados a su restaurante, crear empleados y asignar roles dentro de ese mismo restaurante. Todas estas rutas requieren `Authorization: Bearer <jwt-admin-restaurante>`. El backend obtiene el restaurante del usuario autenticado; Flutter no debe enviar `idRestaurante`.

| Método | Ruta | Uso |
|---|---|---|
| `GET` | `/usuarios` | Lista los usuarios del restaurante del administrador |
| `GET` | `/usuarios/roles-asignables` | Lista roles que se pueden asignar |
| `POST` | `/usuarios` | Crea un usuario vinculado al restaurante |
| `PATCH` | `/usuarios/{idUsuario}/rol` | Cambia el rol de un usuario de ese restaurante |

En Flutter importa `dart:convert` y `package:http/http.dart`. Usa el token guardado después del login en todas las solicitudes:

```dart
Map<String, String> headersConToken(String token) => {
  'Authorization': 'Bearer $token',
  'Content-Type': 'application/json',
};
```

### 1. Cargar roles disponibles

```dart
final response = await http.get(
  Uri.parse('${Baseurl.baseUrl}/usuarios/roles-asignables'),
  headers: headersConToken(token),
);

late int idRolEmpleado;
if (response.statusCode == 200) {
  final List<dynamic> roles = jsonDecode(response.body);
  // Usa idRol del rol EMPLEADO, no asumas que su ID siempre es 3.
  final rolEmpleado = roles.firstWhere((rol) => rol['nombre'] == 'EMPLEADO');
  idRolEmpleado = rolEmpleado['idRol'];
}
```

La respuesta tiene esta forma:

```json
[
  {"idRol": 2, "nombre": "ADMIN_RESTAURANTE"},
  {"idRol": 3, "nombre": "EMPLEADO"}
]
```

Los IDs son de ejemplo. En la pantalla puedes mostrar los nombres y conservar el `idRol` elegido.

### 2. Registrar un empleado

Envía el nombre, usuario, contraseña inicial y el ID del rol que seleccionó el administrador:

```json
{
  "nombre": "Carlos Gómez",
  "user": "carlos.gomez",
  "password": "contraseña-inicial",
  "idRol": 3
}
```

Ejemplo de petición Flutter:

```dart
final response = await http.post(
  Uri.parse('${Baseurl.baseUrl}/usuarios'),
  headers: headersConToken(token),
  body: jsonEncode({
    'nombre': nombreController.text.trim(),
    'user': usuarioController.text.trim(),
    'password': passwordController.text,
    'idRol': idRolEmpleado,
  }),
);

if (response.statusCode == 201) {
  final Map<String, dynamic> usuarioCreado = jsonDecode(response.body);
  // Cierra el formulario y actualiza la lista.
} else {
  // Muestra el mensaje de error devuelto por el backend.
}
```

El backend almacena la contraseña con BCrypt, crea la cuenta activa y la vincula al restaurante del administrador. La respuesta incluye `idUsuario`, nombre, usuario, estado, restaurante y rol, pero nunca la contraseña.

### 3. Listar usuarios del restaurante

```dart
final response = await http.get(
  Uri.parse('${Baseurl.baseUrl}/usuarios'),
  headers: headersConToken(token),
);

if (response.statusCode == 200) {
  final List<dynamic> usuarios = jsonDecode(response.body);
  // Cada elemento incluye idUsuario, nombre, user, activo,
  // idRestaurante, idRol y nombreRol.
}
```

### 4. Cambiar el rol de un usuario

```dart
final response = await http.patch(
  Uri.parse('${Baseurl.baseUrl}/usuarios/$idUsuario/rol'),
  headers: headersConToken(token),
  body: jsonEncode({'idRol': nuevoIdRol}),
);
```

Solo se pueden asignar los roles `ADMIN_RESTAURANTE` y `EMPLEADO`; no se puede otorgar `ADMIN_PLATAFORMA`. El usuario objetivo debe pertenecer al mismo restaurante y el administrador no puede cambiar su propio rol mediante esta ruta. Un `409` al crear indica que el nombre de usuario ya está registrado. Si recibes `401`, vuelve a iniciar sesión; `403` indica que la cuenta no tiene el rol requerido. El mensaje de error suele venir en el campo `mensaje` de la respuesta JSON.

## Resumen de rutas públicas

- `POST /autenticacion/login`
- `POST /autenticacion/logout` requiere JWT
- `GET /restaurantes/listar/restaurantes`
- `GET /restaurantes/consultar/restaurantes/{id}`
- `POST /pedidos/registrar`
- `OPTIONS` (preflight CORS)

El resto requiere JWT. Las rutas `/permisos/**` y el alta administrativa requieren además el rol `ADMIN_PLATAFORMA`. Para operaciones de productos, menús/submenús, consulta de pedidos y ventas también se exige la autoridad del módulo/acción asignada al rol o al restaurante, por ejemplo `PRODUCTOS_CREAR`.
