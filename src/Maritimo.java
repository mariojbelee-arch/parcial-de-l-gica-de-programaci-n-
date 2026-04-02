public class Maritimo extends Envio {

    public Maritimo(String c, String cl, double p, double d){
        super(c, cl, p, d);
    }

    public double calcularTarifa(){
        return (distancia * 800) + (peso * 1000);
    }
}