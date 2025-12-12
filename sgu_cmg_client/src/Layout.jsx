import { useEffect, useState } from "react";
import { getAllUsers, deleteUser, registerUser } from "@services/ApiUser";
import {
  PencilSquareIcon,
  TrashIcon,
} from "@heroicons/react/24/outline";
import { useForm } from "react-hook-form";
import { yupResolver } from "@hookform/resolvers/yup";
import * as yup from "yup";
import { toast, Toaster } from "sonner";
import UpdateUserModal from "@components/UpdateUserModal";
import Swal from "sweetalert2";

const schema = yup
  .object({
    fullName: yup
      .string()
      .required("El campo de nombre es obligatorio")
      .test(
        "no-angle-brackets",
        "No se permiten los caracteres < o >",
        (value) => !/[<>]/.test(value || "")
      ),
    email: yup
      .string()
      .required("El campo de correo es obligatorio")
      .email("Ingresa un correo electrónico válido")
      .test(
        "no-angle-brackets",
        "No se permiten los caracteres < o >",
        (value) => !/[<>]/.test(value || "")
      ),
    phone: yup
      .string()
      .required("El campo de teléfono es obligatorio")
      .test(
        "no-angle-brackets",
        "No se permiten los caracteres < o >",
        (value) => !/[<>]/.test(value || "")
      ),
  })
  .required();

function Layout() {
  const [users, setUsers] = useState([]);
  const [showUpdateModal, setShowUpdateModal] = useState(false);
  const [selectedUser, setSelectedUser] = useState(null);
  const [isSubmitting, setIsSubmitting] = useState(false);

  const {
    register,
    handleSubmit,
    formState: { errors },
    reset,
  } = useForm({
    resolver: yupResolver(schema),
  });

  const fetchUsers = async () => {
    try {
      const data = await getAllUsers();
      setUsers(Array.isArray(data) ? data : data.data);
    } catch (e) {
      toast.error("No se pudieron cargar los usuarios");
    }
  };

  useEffect(() => {
    fetchUsers();
  }, []);

  const handleDelete = async (user) => {
    const result = await Swal.fire({
      title: `¿Desea eliminar al usuario ${user.fullName}?`,
      text: "Esta acción no se puede deshacer",
      icon: "warning",
      showCancelButton: true,
      confirmButtonText: "Si, eliminar",
      cancelButtonText: "Cancelar",
      confirmButtonColor: "#d33",
      cancelButtonColor: "#444646",
      reverseButtons: true,
    });

    if (result.isConfirmed) {
      const id = user.uuid ?? user.id;
      toast.promise(deleteUser(id), {
        loading: "Eliminando usuario...",
        success: () => {
          fetchUsers();
          return `El usuario ${user.fullName} se eliminó con éxito`;
        },
        error: () => "Ocurrió un error al eliminar el usuario",
      });
    }
  };

  const openEdit = (user) => {
    setSelectedUser(user);
    setShowUpdateModal(true);
  };

  const onSubmit = async (data) => {
    setIsSubmitting(true);
    try {
      await toast.promise(registerUser(data), {
        loading: "Registrando usuario...",
        success: (response) => {
          fetchUsers();
          reset();
          return `Registro de ${
            response?.user?.fullName || "usuario"
          } correcto`;
        },
        error: (err) => {
          if (err?.response?.status === 409) {
            return "Ya hay un usuario registrado con esta información";
          }
          return "Ocurrió un error inesperado";
        },
      });
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <>
      <Toaster position="top-center" expand={false} richColors closeButton />
      <div className="min-h-screen bg-light py-5">
        <div className="container-fluid">
          <h1 className="text-center mb-5 fw-bold text-dark">Gestión de Usuarios</h1>
          
          <div className="row g-4">
            {/* Columna Izquierda - Formulario */}
            <div className="col-lg-4">
              <div className="card shadow-sm border-0">
                <div className="card-body">
                  <h5 className="card-title mb-4">Crear Usuario</h5>
                  <form onSubmit={handleSubmit(onSubmit)}>
                    <div className="mb-3">
                      <label htmlFor="fullName" className="form-label">
                        Nombre Completo
                      </label>
                      <input
                        type="text"
                        className={`form-control ${errors.fullName ? 'is-invalid' : ''}`}
                        id="fullName"
                        placeholder="Ingresa el nombre"
                        {...register("fullName")}
                      />
                      {errors.fullName && (
                        <div className="invalid-feedback d-block">
                          {errors.fullName.message}
                        </div>
                      )}
                    </div>

                    <div className="mb-3">
                      <label htmlFor="email" className="form-label">
                        Correo Electrónico
                      </label>
                      <input
                        type="email"
                        className={`form-control ${errors.email ? 'is-invalid' : ''}`}
                        id="email"
                        placeholder="ejemplo@correo.com"
                        {...register("email")}
                      />
                      {errors.email && (
                        <div className="invalid-feedback d-block">
                          {errors.email.message}
                        </div>
                      )}
                    </div>

                    <div className="mb-3">
                      <label htmlFor="phone" className="form-label">
                        Teléfono
                      </label>
                      <input
                        type="text"
                        className={`form-control ${errors.phone ? 'is-invalid' : ''}`}
                        id="phone"
                        placeholder="1234567890"
                        {...register("phone")}
                      />
                      {errors.phone && (
                        <div className="invalid-feedback d-block">
                          {errors.phone.message}
                        </div>
                      )}
                    </div>

                    <button
                      type="submit"
                      className="btn btn-primary w-100"
                      disabled={isSubmitting}
                    >
                      {isSubmitting ? "Registrando..." : "Registrar Usuario"}
                    </button>
                  </form>
                </div>
              </div>
            </div>

            {/* Columna Derecha - Tabla de Usuarios */}
            <div className="col-lg-8">
              <div className="card shadow-sm border-0">
                <div className="card-body">
                  <h5 className="card-title mb-4">Lista de Usuarios</h5>
                  {users.length === 0 ? (
                    <div className="alert alert-info text-center">
                      No hay registros
                    </div>
                  ) : (
                    <div className="table-responsive">
                      <table className="table table-striped table-hover">
                        <thead className="table-light">
                          <tr>
                            <th>Nombre</th>
                            <th>Email</th>
                            <th>Teléfono</th>
                            <th>Creado</th>
                            <th className="text-center">Acciones</th>
                          </tr>
                        </thead>
                        <tbody>
                          {users.map((u) => (
                            <tr key={u.uuid ?? u.id}>
                              <td>{u.fullName}</td>
                              <td>{u.email}</td>
                              <td>{u.phone}</td>
                              <td>{u.createdAt}</td>
                              <td className="text-center">
                                <button
                                  onClick={() => openEdit(u)}
                                  className="btn btn-sm btn-outline-primary me-2"
                                  aria-label={`Editar ${u.fullName}`}
                                >
                                  <PencilSquareIcon className="w-4 h-4" style={{ display: 'inline' }} />
                                </button>
                                <button
                                  onClick={() => handleDelete(u)}
                                  className="btn btn-sm btn-outline-danger"
                                  aria-label={`Eliminar ${u.fullName}`}
                                >
                                  <TrashIcon className="w-4 h-4" style={{ display: 'inline' }} />
                                </button>
                              </td>
                            </tr>
                          ))}
                        </tbody>
                      </table>
                    </div>
                  )}
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <UpdateUserModal
        open={showUpdateModal}
        user={selectedUser}
        onClose={() => {
          setShowUpdateModal(false);
          setSelectedUser(null);
        }}
        onSuccess={() => {
          setShowUpdateModal(false);
          setSelectedUser(null);
          fetchUsers();
        }}
      />
    </>
  );
}

export default Layout;
