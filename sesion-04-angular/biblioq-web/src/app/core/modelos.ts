export type Rol = 'ADMIN' | 'BIBLIOTECARIO' | 'SOCIO';

export interface Usuario {
  id: number;
  nombre: string;
  rol: Rol;
}

export interface Sesion {
  accessToken: string;
  refreshToken: string;
  expiraEnSegundos: number;
  usuario: Usuario;
}

export interface Libro {
  id: number;
  isbn: string;
  titulo: string;
  autores: string;
  categoria: string;
  anio: number;
  disponibles: number;
}

export interface Prestamo {
  id: number;
  fechaPrestamo: string;
  fechaVencimiento: string;
  estado: string;
  titulos: string[];
}

export interface PrestamoCreado {
  idPrestamo: number;
  vence: string;
  codigos: string[];
}
