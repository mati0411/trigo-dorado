package com.trigodorado.dao;

import com.trigodorado.model.Cliente;
import java.sql.SQLException;
import java.util.List;

public interface IClienteDAO {

    boolean insertar(Cliente cliente) throws SQLException;

    Cliente buscarPorRut(String rut) throws SQLException;

    List<Cliente> listarTodos() throws SQLException;
}