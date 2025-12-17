/* ***************************************************************
* Autor............: Giovana Fortunato Costa Gomes
* Matricula........: 202410206
* Inicio...........: 30/04/2025
* Ultima alteracao.: 05/05/2025
* Nome.............: DataTransfer.java 
* Funcao...........: Classe que realiza a transferencia de dados entre as telas,
utilizando o padrao Singleton, que permite que os dados possam ser acessados e passados
entre as telas.
*************************************************************** */

package util;

public class DataTransfer {

  private static final DataTransfer instance = new DataTransfer();

  private int escolha = 0;// variavel que armazena a escolha do usuario da posicao dos trens
  private int controle = 0;// variavel que armazena a escolha do usuario em relacao ao controle de colisao

  private DataTransfer() { }

  /* ***************************************************************
   * Metodo: getInstance
   * Funcao: Retorna a instancia da classe do padrao Singleton,
   * permitindo que os dados sejam acessados e passados entre as telas
   * Parametros: nenhum
   * Retorno: DataTransfer instance, a instancia da classe para permitir a
   * transferencia de dados
   *********************************************************/

  public static DataTransfer getInstance() {
    return instance;
  }

  /* ***************************************************************
   * Metodo: getEscolha
   * Funcao: Retorna a escolha do usuario da posição dos trens
   * Parametros: nenhum
   * Retorno: int, a escolha do usuario da posição dos trens
   * **************************************************************/
  public int getEscolha() {
    return escolha;
  } 

  /****************************************************************
   * Metodo: setEscolha
   * Funcao: Define a escolha do usuario da posição dos trens
   * Parametros: int escolha, a escolha do usuario da posição dos trens
   * Retorno: void
   *****************************************************************/

  public void setEscolha(int escolha) {
    this.escolha = escolha;
  }

  /****************************************************************
   * Metodo: getControle
   * Funcao: Retorna a escolha do usuario em relacao ao controle de colisao
   * Parametros: nenhum
   * Retorno: int, a escolha do usuario em relacao ao controle de colisao
   *******************************************************************/

  public int getControle() {
    return controle;
  }

  /****************************************************************
   * Metodo: setControle
   * Funcao: Define a escolha do usuario em relacao ao controle de colisao
   * Parametros: int controle, a escolha do usuario em relacao ao controle de
   * colisao
   * Retorno: void
   *******************************************************************/
  public void setControle(int controle) {
    this.controle = controle;
  }

}
