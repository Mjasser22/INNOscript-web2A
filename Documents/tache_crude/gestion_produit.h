#ifndef GESTION_PRODUIT_H
#define GESTION_PRODUIT_H

#include <QMainWindow>

QT_BEGIN_NAMESPACE
namespace Ui { class gestion_produit; }
QT_END_NAMESPACE

class gestion_produit : public QMainWindow
{
    Q_OBJECT

public:
    gestion_produit(QWidget *parent = nullptr);
    ~gestion_produit();

private:
    Ui::gestion_produit *ui;
};
#endif // GESTION_PRODUIT_H
