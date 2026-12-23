export type Rol = 'ADMIN' | 'BIBLIOTECARIO' | 'SOCIO';

export interface Usuario {
  id: number;
  nombre: string;
  rol: Rol;
}

export interface Sesion {
  token: string;
  usuario: Usuario;
}

export interface Libro {
  id?: number;
  isbn: string;
  titulo: string;
  editorial: string;
  anio: number;
  idCategoria: number;
  categoria?: string;
}

export interface Categoria {
  id: number;
  nombre: string;
}

export interface FilaPrestamo {
  fecha: string;
  socio: string;
  libro: string;
  ejemplar: string;
  estado: string;
  multa: number;
}
