# Reglas de trabajo del equipo

## Ramas
- `main`: solo código estable y revisado. **Nunca push directo.**
- `develop` (opcional, proyectos grandes): integración antes de pasar a `main`.
- Ramas de trabajo, creadas desde `main` (o `develop`):
  - `feature/descripcion-corta` → funcionalidad nueva
  - `fix/descripcion-corta` → corrección de errores
  - `docs/descripcion-corta` → documentación

## Flujo
1. Tomar o crear un **Issue** y asignárselo.
2. `git checkout main && git pull`
3. `git checkout -b feature/mi-tarea`
4. Commits pequeños y frecuentes.
5. `git push -u origin feature/mi-tarea`
6. Abrir **Pull Request** hacia `main`, enlazar el issue (`Closes #N`).
7. Mínimo **1 revisión aprobada** de otro integrante y CI en verde → merge (squash).
8. Borrar la rama después del merge.

## Commits (Conventional Commits)
```
feat: agrega registro de clientes
fix: corrige cálculo de total con descuento
docs: actualiza README con instrucciones
test: agrega pruebas a ServicioPedidos
refactor: separa lógica de conexión a BD
chore: actualiza dependencias
```

## Reglas
- No subir credenciales: usar `.env` (ignorado) y documentar variables en `.env.example`.
- No subir archivos compilados (`target/`, `bin/`, `build/`, `node_modules/`).
- Cada quien revisa al menos un PR por semana.
- Conflictos de merge: los resuelve quien abre el PR; si hay dudas, se coordina por el chat del grupo.
- Repos de cursos en **privado** hasta que salga la nota final.
