
package ma.dental_ops;

import ma.dental_ops.repository.jdbcMySql.ActeRepositoryImpl;
import ma.dental_ops.service.implementation.ActeServiceImpl;
import ma.dental_ops.ui.controller.ActeController;
import ma.dental_ops.ui.view.ActeView;

import javax.swing.SwingUtilities;

public class TestActeView {

    public static void main(String[] args) {

        ActeRepositoryImpl repository = new ActeRepositoryImpl();

        ActeServiceImpl service = new ActeServiceImpl(repository);

        ActeController controller = new ActeController(service);

        SwingUtilities.invokeLater(() ->
                new ActeView(controller).setVisible(true)
        );
    }
}
