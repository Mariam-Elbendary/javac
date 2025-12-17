import java.io.*;

public class EnhancedParser {
    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            System.out.println("Usage: java EnhancedParser <input-file>");
            return;
        }
        
        File f = new File(args[0]);
        if (!f.exists()) {
            System.err.println("Error: input file not found: " + args[0]);
            return;
        }
        
        // ===== STEP 1: Print Tokens =====
        System.out.println("\n" + "=".repeat(80));
        System.out.println("                         TOKEN ANALYSIS");
        System.out.println("=".repeat(80));
        
        FileInputStream fis1 = new FileInputStream(args[0]);
        JavaCompilerTokenManager tokenManager = new JavaCompilerTokenManager(new SimpleCharStream(fis1));
        
        System.out.printf("%-20s %-25s %-10s %-10s\n", "Token Type", "Lexeme", "Line", "Column");
        System.out.println("-".repeat(80));
        
        Token token;
        while ((token = tokenManager.getNextToken()).kind != JavaCompilerConstants.EOF) {
            String tokenType = getTokenCategory(token.kind);
            System.out.printf("%-20s %-25s %-10d %-10d\n", 
                tokenType, token.image, token.beginLine, token.beginColumn);
        }
        fis1.close();
        
        // ===== STEP 2: Parse and Build AST =====
        System.out.println("\n" + "=".repeat(80));
        System.out.println("                         PARSE TREE (AST)");
        System.out.println("=".repeat(80) + "\n");
        
        JavaCompiler parser = new JavaCompiler(new FileInputStream(args[0]));
        JavaCompiler.enterScope();
        
        try {
            SimpleNode root = parser.Program();
            JavaCompiler.exitScope();
            
            if (!JavaCompiler.semanticErrors.isEmpty()) {
                System.out.println("\n" + "=".repeat(80));
                System.out.println("                      SEMANTIC ERRORS");
                System.out.println("=".repeat(80));
                for (String e : JavaCompiler.semanticErrors) {
                    System.out.println("❌ " + e);
                }
            } else {
                printTree(root, "", true);
                
                // ===== STEP 3: Symbol Table =====
                System.out.println("\n" + "=".repeat(80));
                System.out.println("                        SYMBOL TABLE");
                System.out.println("=".repeat(80) + "\n");
                JavaCompiler.printSymbolTable();
                
                System.out.println("=".repeat(80));
                System.out.println("✅ Analysis completed successfully!");
                System.out.println("=".repeat(80));
            }
        } catch (ParseException pe) {
            System.err.println("\n❌ SYNTAX ERROR at line " + pe.currentToken.beginLine);
            System.err.println(pe.getMessage());
        } catch (Exception e) {
            System.err.println("\n❌ UNEXPECTED ERROR");
            e.printStackTrace();
        }
    }
    
    private static void printTree(Node node, String prefix, boolean isLast) {
        String connector = isLast ? "└── " : "├── ";
        String nodeName = node.toString();
        
        // Get node value if available
        String value = "";
        if (node instanceof SimpleNode) {
            Object val = ((SimpleNode) node).jjtGetValue();
            if (val != null) {
                value = " [" + val + "]";
            }
        }
        
        System.out.println(prefix + connector + nodeName + value);
        
        int childCount = node.jjtGetNumChildren();
        for (int i = 0; i < childCount; i++) {
            Node child = node.jjtGetChild(i);
            String newPrefix = prefix + (isLast ? "    " : "│   ");
            printTree(child, newPrefix, i == childCount - 1);
        }
    }
    
    private static String getTokenCategory(int kind) {
        // Keywords
        if (kind == JavaCompilerConstants.INT || 
            kind == JavaCompilerConstants.BOOLEAN || 
            kind == JavaCompilerConstants.DOUBLE || 
            kind == JavaCompilerConstants.FLOAT || 
            kind == JavaCompilerConstants.LONG || 
            kind == JavaCompilerConstants.SHORT || 
            kind == JavaCompilerConstants.IF || 
            kind == JavaCompilerConstants.ELSE || 
            kind == JavaCompilerConstants.WHILE || 
            kind == JavaCompilerConstants.FOR || 
            kind == JavaCompilerConstants.RETURN || 
            kind == JavaCompilerConstants.BOOLEAN_TRUE || 
            kind == JavaCompilerConstants.BOOLEAN_FALSE) {
            return "KEYWORD";
        }
        
        // Identifiers
        if (kind == JavaCompilerConstants.IDENTIFIER) {
            return "IDENTIFIER";
        }
        
        // Numeric Literals
        if (kind == JavaCompilerConstants.INTEGER_LITERAL || 
            kind == JavaCompilerConstants.FLOAT_LITERAL) {
            return "NUMERIC";
        }
        
        // Operators (arithmetic, logical, relational, assignment)
        if (kind == JavaCompilerConstants.ASSIGN || 
            kind == JavaCompilerConstants.PLUS || 
            kind == JavaCompilerConstants.MINUS || 
            kind == JavaCompilerConstants.MUL || 
            kind == JavaCompilerConstants.DIV || 
            kind == JavaCompilerConstants.LT || 
            kind == JavaCompilerConstants.GT || 
            kind == JavaCompilerConstants.EQ || 
            kind == JavaCompilerConstants.AND || 
            kind == JavaCompilerConstants.OR || 
            kind == JavaCompilerConstants.NOT) {
            return "OPERATOR";
        }
        
        // Special Characters (punctuation/delimiters)
        if (kind == JavaCompilerConstants.SEMI || 
            kind == JavaCompilerConstants.LPAREN || 
            kind == JavaCompilerConstants.RPAREN || 
            kind == JavaCompilerConstants.LBRACE || 
            kind == JavaCompilerConstants.RBRACE) {
            return "SPECIAL_CHARACTER";
        }
        
        return "UNKNOWN";
    }
}