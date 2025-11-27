import { useState } from "react";
import "./App.css";

function App() {
  const [email, setEmail] = useState("");
  const [ruc, setRuc] = useState("");
  const [cedula, setCedula] = useState("");
  const [placa, setPlaca] = useState("");

  const [contribuyente, setContribuyente] = useState(null);
  const [vehiculo, setVehiculo] = useState(null);
  const [licencia, setLicencia] = useState(null);

  const [loading, setLoading] = useState(false);
  const [mensaje, setMensaje] = useState("");

  const limpiarMensajes = () => {
    setMensaje("");
  };

  const consultarContribuyente = async () => {
    limpiarMensajes();
    setContribuyente(null);

    if (!ruc) {
      setMensaje("Ingrese un RUC.");
      return;
    }

    try {
      setLoading(true);
      const res = await fetch(`http://localhost:8080/api/contribuyente/${ruc}`);
      if (!res.ok) throw new Error();
      const data = await res.json();
      setContribuyente(data);
    } catch (e) {
      setMensaje("No se pudo consultar el contribuyente.");
    } finally {
      setLoading(false);
    }
  };

  const consultarVehiculo = async () => {
    limpiarMensajes();
    setVehiculo(null);

    if (!placa) {
      setMensaje("Ingrese una placa.");
      return;
    }

    try {
      setLoading(true);
      const res = await fetch(`http://localhost:8080/api/vehiculo/${placa}`);
      if (!res.ok) throw new Error();
      const data = await res.json();
      setVehiculo(data);
    } catch (e) {
      setMensaje("No se pudo consultar el vehículo.");
    } finally {
      setLoading(false);
    }
  };

  const consultarLicencia = async () => {
    limpiarMensajes();
    setLicencia(null);

    if (!cedula) {
      setMensaje("Ingrese una cédula.");
      return;
    }

    try {
      setLoading(true);
      const res = await fetch(`http://localhost:8080/api/licencia/${cedula}`);
      if (!res.ok) throw new Error();
      const data = await res.json();
      setLicencia(data);
    } catch (e) {
      setMensaje("No se pudo consultar la licencia / puntos.");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="app">
      <h1>Sistema de Consulta SRI / ANT</h1>

      <div className="panel">
        <div className="campo">
          <label>Correo electrónico (solo informativo)</label>
          <input
            type="email"
            placeholder="ejemplo@correo.com"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
          />
        </div>
      </div>

      {mensaje && <div className="alerta">{mensaje}</div>}
      {loading && <div className="alerta info">Consultando...</div>}

      {/* 1. Contribuyente */}
      <div className="panel">
        <h2>1. Datos del contribuyente (SRI)</h2>
        <div className="fila">
          <div className="campo">
            <label>RUC</label>
            <input
              type="text"
              value={ruc}
              onChange={(e) => setRuc(e.target.value)}
              placeholder="Ingrese el RUC"
            />
          </div>
          <button onClick={consultarContribuyente}>Consultar contribuyente</button>
        </div>

        {contribuyente && (
          <table className="tabla">
            <tbody>
              <tr>
                <th>RUC</th>
                <td>{contribuyente.ruc}</td>
              </tr>
              <tr>
                <th>Nombre / Razón social</th>
                <td>{contribuyente.razonSocial}</td>
              </tr>
              <tr>
                <th>Tipo contribuyente</th>
                <td>{contribuyente.tipoContribuyente}</td>
              </tr>
              <tr>
                <th>Estado</th>
                <td>{contribuyente.estadoContribuyente}</td>
              </tr>
            </tbody>
          </table>
        )}
      </div>

      {/* 2. Vehículo */}
      <div className="panel">
        <h2>2. Datos del vehículo (SRI)</h2>
        <div className="fila">
          <div className="campo">
            <label>Placa</label>
            <input
              type="text"
              value={placa}
              onChange={(e) => setPlaca(e.target.value.toUpperCase())}
              placeholder="Ej: ABC1234"
            />
          </div>
          <button onClick={consultarVehiculo}>Consultar vehículo</button>
        </div>

        {vehiculo && vehiculo.numeroPlaca && (
          <table className="tabla">
            <tbody>
              <tr>
                <th>Placa</th>
                <td>{vehiculo.numeroPlaca}</td>
              </tr>
              <tr>
                <th>Marca</th>
                <td>{vehiculo.descripcionMarca}</td>
              </tr>
              <tr>
                <th>Modelo</th>
                <td>{vehiculo.descripcionModelo}</td>
              </tr>
              <tr>
                <th>Año</th>
                <td>{vehiculo.anioAuto ?? "N/D"}</td>
              </tr>
              <tr>
                <th>Último año pagado</th>
                <td>{vehiculo.ultimoAnioPagado ?? "N/D"}</td>
              </tr>
            </tbody>
          </table>
        )}
      </div>

      {/* 3. Licencia / ANT */}
      <div className="panel">
        <h2>3. Licencia y puntos (ANT)</h2>
        <div className="fila">
          <div className="campo">
            <label>Cédula</label>
            <input
              type="text"
              value={cedula}
              onChange={(e) => setCedula(e.target.value)}
              placeholder="Número de cédula"
            />
          </div>
          <button onClick={consultarLicencia}>Consultar licencia / puntos</button>
        </div>

        {licencia && (
          <table className="tabla">
            <tbody>
              <tr>
                <th>Nombre</th>
                <td>{licencia.nombre || "N/D"}</td>
              </tr>
              <tr>
                <th>Número de licencia</th>
                <td>{licencia.numeroLicencia || "N/D"}</td>
              </tr>
              <tr>
                <th>Clase</th>
                <td>{licencia.claseLicencia || "N/D"}</td>
              </tr>
              <tr>
                <th>Fecha emisión</th>
                <td>{licencia.fechaEmision || "N/D"}</td>
              </tr>
              <tr>
                <th>Fecha caducidad</th>
                <td>{licencia.fechaCaducidad || "N/D"}</td>
              </tr>
              <tr>
                <th>Restricciones</th>
                <td>{licencia.restricciones || "N/D"}</td>
              </tr>
              <tr>
                <th>Puntos</th>
                <td>{licencia.puntos}</td>
              </tr>
            </tbody>
          </table>
        )}
      </div>

      <footer className="footer">
        <span>Demo React · SRI / ANT</span>
      </footer>
    </div>
  );
}

export default App;
