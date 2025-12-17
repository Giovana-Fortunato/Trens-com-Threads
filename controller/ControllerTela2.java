/* ***************************************************************
* Autor............: Giovana Fortunato Costa Gomes
* Matricula........: 202410206
* Inicio...........: 30/04/2025
* Ultima alteracao.: 05/05/2025
* Nome.............: ControllerTela2.java
* Funcao...........: Classe que controla a segunda tela da aplicacao, realizando por meio de timers a chamada dos metodos de movimentacao dos trens e chamando os metodos que nao permitem a colisao entre os trens
*************************************************************** */

package controller;
//importacoes necessarias para que a simulacao funcione

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Slider;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import model.TremAzulThread;
import model.TremRoxoThread;
import util.DataTransfer;
import javafx.scene.Node;

public class ControllerTela2 implements Initializable {

  @FXML
  private Slider slider_trem1;
  @FXML
  private Slider slider_trem2;
  @FXML
  private ImageView train1_imagem, train2_imagem, reset_imagem, voltarTelaInicial_imagem, fecharProgama_imagem;

  Stage stageAtual, proximoStage;

  @FXML
  private ChoiceBox<String> choicebox_tela2_1, choicebox_tela2_2;

  TremAzulThread tremAzulThread;//Instanciando o objeto tremAzulThread da classe TremAzulThread
  TremRoxoThread tremRoxoThread;//Instanciando o objeto tremRoxoThread da classe TremRoxoThread

  String[] opcoesDeInicializacao = { "Superior esquerdo / Superior direito", "Inferior esquerdo / Inferior direito","Superior esquedo / Inferior direito", "Inferior esquerdo / Superior direito" };// Vetor de opcoes de inicializacao dos trens para serem exibidos na choicebox
  String[] opcoesDeControleDeColisao = { "Variaveis de travamento", " Estrita Alternancia", "Solucao de Peterson", "Com colisao"}; 
  
  DataTransfer dataTransfer = DataTransfer.getInstance();
  //Variaveis de Travamento
  public static volatile int variavelDeTravamento1 = 0;
  public static volatile int variavelDeTravamento2 = 0;
  //Estrita Alternancia
  public static volatile int turno1EA = 0;
  public static volatile int turno2EA = 0;
  //Solucao de Peterson
  public static volatile int turno1SP;
  public static volatile boolean[] interesseNaRegiao1 = {false, false};
  public static volatile int turno2SP;
  public static volatile boolean[] interesseNaRegiao2 = {false, false};

  @Override//Sobrescrevendo o metodo initialize
  public void initialize(URL location, ResourceBundle resources) {

    choicebox_tela2_1.getItems().addAll(opcoesDeInicializacao);
    choicebox_tela2_2.getItems().addAll(opcoesDeControleDeColisao);
    choicebox_tela2_1.setValue(opcoesDeInicializacao[dataTransfer.getEscolha()]);
    choicebox_tela2_2.setValue(opcoesDeControleDeColisao[dataTransfer.getControle()]);

    choicebox_tela2_1.setOnAction(this::getEscolha);
    choicebox_tela2_2.setOnAction(this::getColisao);


   /* *if (tremAzulThread !=null) {
      //Para o timer de movimento do trem 1 caso ele ainda esteja executando ao mudarmos de tela
      tremAzulThread.getTimerDeMovimento().stop();
    }

    if (tremRoxoThread !=null) {
      //Para o timer de movimento do trem 2 caso ele ainda esteja executando ao mudarmos de tela
      tremRoxoThread.getTimerDeMovimento().stop();
    }*/

    switch (dataTransfer.getEscolha()) {// define a posicao inicial dos trens de acordo com a escolha do usuario na tela 1

      case 0://Caso a escolha seja 0 a imagem do trem 1 sera posicionado no canto superior esquerdo e a imagem do trem 2 no canto superior direito
        tremAzulThread = new TremAzulThread(0, train1_imagem, slider_trem1, dataTransfer.getControle());
        tremRoxoThread = new TremRoxoThread(1, train2_imagem, slider_trem2, dataTransfer.getControle());
        break;

      case 1://Caso a escolha seja 1 a imagem do trem 1 sera posicionado no canto inferior esquerdo e a imagem do trem 2 no canto inferior direito
        tremAzulThread = new TremAzulThread(2, train1_imagem, slider_trem1, dataTransfer.getControle());
        tremRoxoThread = new TremRoxoThread(3, train2_imagem, slider_trem2, dataTransfer.getControle());
        break;

      case 2://Caso a escolha seja 2 a imagem do trem 1 sera posicionado no canto superior esquerdo e a imagem do trem 2 no canto inferior direito
        tremAzulThread = new TremAzulThread(0, train1_imagem, slider_trem1, dataTransfer.getControle());
        tremRoxoThread = new TremRoxoThread(3, train2_imagem, slider_trem2, dataTransfer.getControle());
        break; 

      case 3://Caso a escolha seja 3 a imagem do trem 1 sera posicionado no canto inferior esquerdo e a imagem do trem 2 no canto superior direito
        tremAzulThread = new TremAzulThread(2, train1_imagem, slider_trem1, dataTransfer.getControle());
        tremRoxoThread = new TremRoxoThread(1, train2_imagem, slider_trem2, dataTransfer.getControle());
        break;

      default:
        break;
    }

    tremAzulThread.start();//Inicia a thread do trem 1
    tremRoxoThread.start();//Inicia o thread do trem 2


  }//Fim do metodo initialize

  /* ***************************************************************
  * Metodo: getEscolha
  * Funcao: Metodo que e chamado quando o usuario escolhe uma opcao na choicebox, permitindo 
  * assim que a animacao mude caso o usuario escolha uma nova posicao inicial para os trens
  * Parametros: um ActionEvent event que e o evento de escolher uma opcao na choicebox
  * Retorno: void
  *************************************************************** */
  public void getEscolha(ActionEvent event) {
    if (dataTransfer.getEscolha() != choicebox_tela2_1.getSelectionModel().getSelectedIndex()){
      dataTransfer.setEscolha(choicebox_tela2_1.getSelectionModel().getSelectedIndex());
      posicionarTrens();//Chama o metodo posicionarTrens que reinicia a animacao e define a posicao inicial dos trens de acordo com a nova escolha do usuario

    }//Fim do if
  }//Fim do metodo getEscolha

  /* ***************************************************************
  * Metodo: getColisao
  * Funcao: Metodo que e chamado quando o usuario escolhe uma opcao na choicebox de controle de colisao, 
  * permitindo  que a animacao mude caso o usuario escolha um novo controle de colisao para os trens
  * Parametros: um ActionEvent event que e o evento de escolher uma opcao na choicebox
  * Retorno: void
  *************************************************************** */
  public void getColisao(ActionEvent event) {
    if (dataTransfer.getControle() != choicebox_tela2_2.getSelectionModel().getSelectedIndex()){
      dataTransfer.setControle(choicebox_tela2_2.getSelectionModel().getSelectedIndex());
      posicionarTrens();//Chama o metodo posicionarTrens que reinicia a animacao e define a posicao inicial dos trens de acordo com a nova escolha do usuario

    }//Fim do if
  }//Fim do metodo getColisao

  @FXML

  /* ***************************************************************
  * Metodo: voltar
  * Funcao: Metodo que e chamado quando a imagem voltarTelaInicial_imagem eh clicada, permitindo 
  * assim que o usuario retorne para a tela 1, e possa escolher novamente a posicao inicial dos trens
  * Parametros: um MouseEvent event que e o evento de clicar na imagem voltarTelaInicial_imagem
  * Retorno: void
  *************************************************************** */
  public void voltar(MouseEvent event) throws IOException {

    
    tremAzulThread.getTimerDeMovimento().stop();//Para o timer de movimento do trem 1
    tremRoxoThread.getTimerDeMovimento().stop();//Para o timer de movimento do trem 2
    
    variavelDeTravamento1 = 0;
    variavelDeTravamento2 = 0;
    turno1EA = 0;
    turno2EA = 0;
    interesseNaRegiao1[0] = false;
    interesseNaRegiao1[1] = false;
    interesseNaRegiao2[0] = false;
    interesseNaRegiao2[1] = false;

    FXMLLoader loader = new FXMLLoader(getClass().getResource("../view/tela1.fxml"));
    Parent root = loader.load();
    Scene scene = new Scene(root);
    stageAtual = (Stage) ((Node) event.getSource()).getScene().getWindow();
    Image icon = new Image(getClass().getResourceAsStream("../assets/trem_icon.png"));

    proximoStage = new Stage();//Cria um novo Stage
    proximoStage.setScene(scene);//Define a cena no proximoStage
    proximoStage.setTitle("Simulador de Trens");
    proximoStage.getIcons().add(icon);
    proximoStage.resizableProperty().setValue(false);
    proximoStage.initStyle(StageStyle.UNDECORATED);
    proximoStage.show();

    stageAtual.close();//Fecha o stageAtual

  }//Fim do metodo voltar

  @FXML

  /* ***************************************************************
  * Metodo: resetar
  * Funcao: Metodo que e chamado quando a imagem reset_imagem eh clicada, permitindo assim que o 
  * usuario reinicie a animacao de acordo a posicao dos trens escolhida , e possa escolher novamente a posicao inicial dos trens
  * Parametros: um MouseEvent event que e o evento de clicar na imagem reset_imagem
  * Retorno: void
  *************************************************************** */
  public void resetar(MouseEvent event) throws IOException {
    posicionarTrens();
  }

  @FXML

  /* ***************************************************************
  * Metodo: fecharPrograma
  * Funcao: Fecha a aplicacao quando o usuario clica na imagem fecharPrograma_imagem
  * Parametros: um MouseEvent event que e o evento de clicar na imagem de id fecharPrograma_imagem
  * Retorno: void
  *************************************************************** */

  public void fecharPrograma(MouseEvent event) {
    System.exit(0);
  }

  /* ***************************************************************
  * Metodo: posicionarTrens
  * Funcao: Metodo que define a posicao inicial dos trens de acordo com a escolha do usuario no momento em que ele e chamado, 
  * junto a isso reinicia o valor da velocidade dos trens, reinicia as threads e os timers de movimento dos trens, garantindo 
  * a execucao correta da animacao
  * Parametros: nenhum
  * Retorno: void
  *************************************************************** */
  private void posicionarTrens() {

    tremAzulThread.getTimerDeMovimento().stop();
    tremRoxoThread.getTimerDeMovimento().stop();

    switch (dataTransfer.getEscolha()) {//Switch que define a posicao inicial dos trens de acordo com a escolha do usuario na tela 1

      case 0://Caso a escolha seja 0 a imagem do trem 1 sera posicionado no canto superior esquerdo e a imagem do trem 2 no canto superior direito
        
        tremAzulThread = new TremAzulThread(0, train1_imagem, slider_trem1, dataTransfer.getControle());
        
        tremAzulThread.setPosicaoInicial(0);
        tremAzulThread.setSolucao(dataTransfer.getControle());
        tremAzulThread.resetPosicao();

        tremRoxoThread = new TremRoxoThread(1, train2_imagem, slider_trem2, dataTransfer.getControle());

        //Define a posicao inicial do trem 2 como 1, a solucao de controle de colisao escolhida pelo usuario e reseta a posicao do trem 2, isso e necessario para que o trem 2 possa se movimentar corretamente apos a mudanca de posicao
        tremRoxoThread.setPosicaoInicial(1);
        tremRoxoThread.setSolucao(dataTransfer.getControle());
        tremRoxoThread.resetPosicao();
      
      break;

      case 1://Caso a escolha seja 1 a imagem do trem 1 sera posicionado no canto inferior esquerdo e a imagem do trem 2 no canto inferior direito

        tremAzulThread = new TremAzulThread(0, train1_imagem, slider_trem1, dataTransfer.getControle());

        //Define a posicao inicial do trem 1 como 2, a solucao de controle de colisao escolhida pelo usuario e reseta a posicao do trem 1, isso e necessario para que o trem 1 possa se movimentar corretamente apos a mudanca de posicao
        tremAzulThread.setPosicaoInicial(2);
        tremAzulThread.setSolucao(dataTransfer.getControle());
        tremAzulThread.resetPosicao();

        tremRoxoThread = new TremRoxoThread(1, train2_imagem, slider_trem2, dataTransfer.getControle());

        //Define a posicao inicial do trem 2 como 3, a solucao de controle de colisao escolhida pelo usuario e reseta a posicao do trem 2, isso e necessario para que o trem 2 possa se movimentar corretamente apos a mudanca de posicao
        tremRoxoThread.setPosicaoInicial(3);
        tremRoxoThread.setSolucao(dataTransfer.getControle());
        tremRoxoThread.resetPosicao();
        
      break;

      case 2://Caso a escolha seja 2 a imagem do trem 1 sera posicionado no canto superior esquerdo e a imagem do trem 2 no canto inferior direito

        tremAzulThread = new TremAzulThread(0, train1_imagem, slider_trem1, dataTransfer.getControle());

        //Define a posicao inicial do trem 1 como 0, a solucao de controle de colisao escolhida pelo usuario e reseta a posicao do trem 1, isso e necessario para que o trem 1 possa se movimentar corretamente apos a mudanca de posicao
        tremAzulThread.setPosicaoInicial(0);
        tremAzulThread.setSolucao(dataTransfer.getControle());
        tremAzulThread.resetPosicao();

        tremRoxoThread = new TremRoxoThread(1, train2_imagem, slider_trem2, dataTransfer.getControle());

        //Define a posicao inicial do trem 2 como 3, a solucao de controle de colisao escolhida pelo usuario e reseta a posicao do trem 2, isso e necessario para que o trem 2 possa se movimentar corretamente apos a mudanca de posicao
        tremRoxoThread.setPosicaoInicial(3);
        tremRoxoThread.setSolucao(dataTransfer.getControle());
        tremRoxoThread.resetPosicao();

      break;
      
      case 3://Caso a escolha seja 3 a imagem do trem 1 sera posicionado no canto inferior esquerdo e a imagem do trem 2 no canto superior direito

        tremAzulThread = new TremAzulThread(0, train1_imagem, slider_trem1, dataTransfer.getControle());

        //Define a posicao inicial do trem 1 como 2, a solucao de controle de colisao escolhida pelo usuario e reseta a posicao do trem 1, isso e necessario para que o trem 1 possa se movimentar corretamente apos a mudanca de posicao
        tremAzulThread.setPosicaoInicial(2);
        tremAzulThread.setSolucao(dataTransfer.getControle());
        tremAzulThread.resetPosicao();

        tremRoxoThread = new TremRoxoThread(1, train2_imagem, slider_trem2, dataTransfer.getControle());

        //Define a posicao inicial do trem 2 como 1, a solucao de controle de colisao escolhida pelo usuario e reseta a posicao do trem 2, isso e necessario para que o trem 2 possa se movimentar corretamente apos a mudanca de posicao
        tremRoxoThread.setPosicaoInicial(1);
        tremRoxoThread.setSolucao(dataTransfer.getControle());
        tremRoxoThread.resetPosicao();
        
      break;

      default:
        // Caso a escolha seja diferente de 0, 1, 2 ou 3, um erro sera exibido e a aplicacao sera encerrada
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erro");
        alert.setHeaderText("Erro");
        alert.setContentText("Um erro inesperado ocorreu. Reinicie a aplicação.");
        alert.showAndWait();
        System.exit(0);
      break;

    }//Fim do switch que define a posicao inicial dos trens

      slider_trem1.setValue(1);//Define o valor inicial do slider_trem1 como 1
      slider_trem2.setValue(1);//Define o valor inicial do slider_trem2 como 1

      tremAzulThread.start();//Inicia a thread do trem 1
      tremRoxoThread.start();//Inicia a thread do trem 2

      //Reinicia as variaveis de travamento e interesse nas regioes para que a proxima vez que o usuario escolha uma nova posicao inicial para os trens, os trens possam se movimentar corretamente
      variavelDeTravamento1 = 0;
      variavelDeTravamento2 = 0;
      turno1EA = 0;
      turno2EA = 0;
      interesseNaRegiao1[0] = false;
      interesseNaRegiao1[1] = false;
      interesseNaRegiao2[0] = false;
      interesseNaRegiao2[1] = false;

  }

}//Fim da classe ControllerTela2

