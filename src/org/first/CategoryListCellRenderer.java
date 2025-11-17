package org.first;

import javax.swing.*;
import java.awt.*;

public class CategoryListCellRenderer extends JPanel implements ListCellRenderer<Category> {
    private JLabel iconLabel;
    private JLabel nameLabel;
    private JLabel typeLabel;

    public CategoryListCellRenderer() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        iconLabel = new JLabel();
        nameLabel = new JLabel();

        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        leftPanel.add(iconLabel);
        leftPanel.add(nameLabel);

        typeLabel = new JLabel();
        typeLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        typeLabel.setForeground(Color.GRAY);

        add(leftPanel, BorderLayout.WEST);
        add(typeLabel, BorderLayout.EAST);
    }

    @Override
    public Component getListCellRendererComponent(JList<? extends Category> list,
                                                  Category category, int index, boolean isSelected, boolean cellHasFocus) {

        iconLabel.setText(category.getIcon());
        nameLabel.setText(category.getName());
        typeLabel.setText(category.getType() == CategoryType.INCOME ? "收入" : "支出");

        if (isSelected) {
            setBackground(list.getSelectionBackground());
            nameLabel.setForeground(list.getSelectionForeground());
        } else {
            setBackground(list.getBackground());
            nameLabel.setForeground(list.getForeground());
        }

        return this;
    }
}

