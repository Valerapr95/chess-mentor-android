package com.karetskikh.chessmentor.core

/** Offline chess rules. Coordinates are algebraic, for example e2 and e4. */
data class ChessMove(val from: String, val to: String, val promotion: Char? = null)
data class MoveResult(val position: BoardPosition, val move: ChessMove, val check: Boolean, val mate: Boolean, val stalemate: Boolean, val drawReason: String? = null)
class ChessGame(initial: BoardPosition = BoardPosition.fromFen(BoardPosition.INITIAL_FEN)) {
    var position: BoardPosition = initial
        private set
    private val previous = mutableListOf<BoardPosition>()
    val history: List<BoardPosition> get() = previous.toList()

    private fun idx(s: String): Int {
        require(s.length == 2 && s[0] in 'a'..'h' && s[1] in '1'..'8')
        return (8 - s[1].digitToInt()) * 8 + (s[0] - 'a')
    }
    private fun sq(i: Int) = "" + ('a' + i % 8) + (8 - i / 8)
    private fun white(p: Char) = p.isUpperCase()
    private fun mine(p: Char, side: Char) = white(p) == (side == 'w')
    private fun at(b: List<Char?>, x: Int, y: Int): Char? = if(x in 0..7 && y in 0..7) b[y*8+x] else null
    private fun attacked(b: List<Char?>, square: Int, byWhite: Boolean): Boolean {
        val tx=square%8;val ty=square/8
        val pawnY=ty+(if(byWhite) 1 else -1)
        for(dx in listOf(-1,1)) if(at(b,tx+dx,pawnY)==if(byWhite)'P' else 'p')return true
        for((dx,dy) in listOf(1 to 2,2 to 1,-1 to 2,-2 to 1,1 to -2,2 to -1,-1 to -2,-2 to -1))
            if(at(b,tx+dx,ty+dy)==if(byWhite)'N' else 'n')return true
        for(dx in -1..1)for(dy in -1..1)if((dx!=0||dy!=0)&&at(b,tx+dx,ty+dy)==if(byWhite)'K' else 'k')return true
        for(dx in -1..1)for(dy in -1..1) {
            if(dx==0&&dy==0)continue
            var x=tx+dx;var y=ty+dy
            while(x in 0..7&&y in 0..7){
                val p=at(b,x,y)
                if(p!=null){
                    if(white(p)==byWhite){
                        val t=p.uppercaseChar()
                        if(t=='Q'||(dx==0||dy==0)&&t=='R'||(dx!=0&&dy!=0)&&t=='B')return true
                    }
                    break
                }
                x+=dx;y+=dy
            }
        }
        return false
    }
    fun inCheck(p: BoardPosition=position, side: Char=p.activeColor): Boolean {
        val king=if(side=='w')'K' else 'k'
        val k=p.squares.indexOf(king)
        return k<0 || attacked(p.squares,k,side=='b')
    }
    private fun pseudo(p: BoardPosition): List<ChessMove> {
        val b=p.squares;val side=p.activeColor;val out=mutableListOf<ChessMove>()
        fun add(a:Int,x:Int,y:Int,promote:Boolean=false){
            if(x !in 0..7||y !in 0..7)return
            val dest=y*8+x;val target=b[dest]
            if(target!=null&&(mine(target,side)||target.uppercaseChar()=='K'))return
            if(promote)for(t in "qrbn")out.add(ChessMove(sq(a),sq(dest),t))
            else out.add(ChessMove(sq(a),sq(dest)))
        }
        for(a in b.indices){
            val piece=b[a]?:continue
            if(!mine(piece,side))continue
            val x=a%8;val y=a/8
            when(piece.uppercaseChar()){
                'P'->{
                    val d=if(side=='w')-1 else 1
                    if(at(b,x,y+d)==null){
                        add(a,x,y+d,y+d==0||y+d==7)
                        if(y==(if(side=='w')6 else 1)&&at(b,x,y+2*d)==null)add(a,x,y+2*d)
                    }
                    for(dx in listOf(-1,1)){
                        val t=at(b,x+dx,y+d)
                        if(t!=null&&!mine(t,side)&&t.uppercaseChar()!='K')add(a,x+dx,y+d,y+d==0||y+d==7)
                        else if(x+dx in 0..7 && y+d in 0..7 && sq((y+d)*8+x+dx)==p.enPassant && at(b,x+dx,y)==(if(side=='w')'p' else 'P')) add(a,x+dx,y+d)
                    }
                }
                'N'->for((dx,dy) in listOf(1 to 2,2 to 1,-1 to 2,-2 to 1,1 to -2,2 to -1,-1 to -2,-2 to -1))add(a,x+dx,y+dy)
                'K'->{
                    for(dx in -1..1)for(dy in -1..1)if(dx!=0||dy!=0)add(a,x+dx,y+dy)
                    val row=if(side=='w')7 else 0
                    val kingStart=if(side=='w')'K' else 'k'
                    if(y==row&&x==4&&piece==kingStart&&!inCheck(p,side)){
                        val enemy=side=='b'
                        if((if(side=='w')'K' else 'k') in p.castling &&
                            b[row*8+5]==null&&b[row*8+6]==null&&b[row*8+7]==(if(side=='w')'R' else 'r') &&
                            !attacked(b,row*8+5,enemy)&&!attacked(b,row*8+6,enemy))add(a,6,row)
                        if((if(side=='w')'Q' else 'q') in p.castling &&
                            b[row*8+1]==null&&b[row*8+2]==null&&b[row*8+3]==null&&b[row*8]==(if(side=='w')'R' else 'r') &&
                            !attacked(b,row*8+3,enemy)&&!attacked(b,row*8+2,enemy))add(a,2,row)
                    }
                }
                else->{
                    val dirs=mutableListOf<Pair<Int,Int>>()
                    if(piece.uppercaseChar() in "RQ")dirs+=listOf(1 to 0,-1 to 0,0 to 1,0 to -1)
                    if(piece.uppercaseChar() in "BQ")dirs+=listOf(1 to 1,1 to -1,-1 to 1,-1 to -1)
                    for((dx,dy) in dirs){
                        var nx=x+dx;var ny=y+dy
                        while(nx in 0..7&&ny in 0..7){
                            val target=at(b,nx,ny)
                            if(target!=null&&mine(target,side))break
                            add(a,nx,ny)
                            if(target!=null)break
                            nx+=dx;ny+=dy
                        }
                    }
                }
            }
        }
        return out
    }
    private fun apply(p: BoardPosition,m:ChessMove):BoardPosition {
        val a=idx(m.from);val z=idx(m.to);val b=p.squares.toMutableList()
        val piece=b[a]?:error("No piece");val target=b[z]
        val isPawn=piece.uppercaseChar()=='P'
        val epCapture=isPawn&&a%8!=z%8&&target==null
        if(epCapture)b[z+(if(p.activeColor=='w')8 else -8)]=null
        b[a]=null
        b[z]=if(isPawn&&(z/8==0||z/8==7)) {
            val promotion=m.promotion?:'q'
            require(promotion.lowercaseChar() in "qrbn")
            if(p.activeColor=='w')promotion.uppercaseChar() else promotion.lowercaseChar()
        } else piece
        if(piece.uppercaseChar()=='K'&&kotlin.math.abs(a%8-z%8)==2){
            val row=a/8
            if(z%8==6){b[row*8+5]=b[row*8+7];b[row*8+7]=null}
            else {b[row*8+3]=b[row*8];b[row*8]=null}
        }
        var rights=p.castling.replace("-","")
        if(piece=='K')rights=rights.replace("K","").replace("Q","")
        if(piece=='k')rights=rights.replace("k","").replace("q","")
        if(a==63||z==63)rights=rights.replace("K","")
        if(a==56||z==56)rights=rights.replace("Q","")
        if(a==7||z==7)rights=rights.replace("k","")
        if(a==0||z==0)rights=rights.replace("q","")
        val ep=if(isPawn&&kotlin.math.abs(a/8-z/8)==2)sq((a+z)/2) else "-"
        return BoardPosition(b,if(p.activeColor=='w')'b' else 'w',rights.ifEmpty{"-"},ep,
            if(isPawn||target!=null||epCapture)0 else p.halfmoveClock+1,
            p.fullmoveNumber+(if(p.activeColor=='b')1 else 0))
    }
    private fun repetitionKey(p:BoardPosition):String {
        val ep=if(p.enPassant!="-" && legalMoves(p).any { m ->
            m.to==p.enPassant && p.squares[idx(m.from)]?.uppercaseChar()=='P'
        })p.enPassant else "-"
        return p.squares.joinToString("") { it?.toString() ?: "." }+
            "|"+p.activeColor+"|"+p.castling+"|"+ep
    }
    fun repetitionCount():Int {
        val key=repetitionKey(position)
        return (previous + position).count { repetitionKey(it)==key }
    }
    fun canClaimDraw():Boolean = repetitionCount()>=3 || position.halfmoveClock>=100
    fun automaticDrawReason():String? {
        if(repetitionCount()>=5)return "Пятикратное повторение позиции"
        if(position.halfmoveClock>=150)return "Правило 75 ходов"
        if(insufficientMaterial())return "Недостаточно материала"
        return null
    }
    fun insufficientMaterial():Boolean {
        val remaining=position.squares.mapIndexedNotNull { i,p -> if(p!=null&&p.uppercaseChar()!='K') i to p else null }
        if(remaining.isEmpty())return true
        if(remaining.any { it.second.uppercaseChar() in "PRQ" })return false
        if(remaining.size==1)return remaining.single().second.uppercaseChar() in "BN"
        if(remaining.all { it.second.uppercaseChar()=='B' }) {
            return remaining.map { (i,_) -> (i/8+i%8)%2 }.distinct().size==1
        }
        return false
    }
    fun legalMoves(p:BoardPosition=position):List<ChessMove> =
        pseudo(p).filter { m->!inCheck(apply(p,m),p.activeColor) }
    fun sanHistory():List<String> = moveHistory.indices.map { i -> sanFor(previous[i],moveHistory[i]) }
    private fun sanFor(p:BoardPosition,m:ChessMove):String {
        val a=idx(m.from);val z=idx(m.to)
        val piece=p.squares[a]?:error("Missing piece")
        val type=piece.uppercaseChar()
        val castling=type=='K' && kotlin.math.abs(a%8-z%8)==2
        val next=apply(p,m)
        val check=inCheck(next,next.activeColor)
        val mate=check && legalMoves(next).isEmpty()
        val suffix=if(mate)"#" else if(check)"+" else ""
        if(castling)return (if(z%8==6)"O-O" else "O-O-O")+suffix
        val capture=p.squares[z]!=null || (type=='P'&&a%8!=z%8)
        val letter=if(type=='P')"" else type.toString()
        val candidates=if(type=='P')emptyList() else legalMoves(p).filter {
            it.to==m.to && it.from!=m.from && p.squares[idx(it.from)]?.uppercaseChar()==type
        }
        val ambiguity=if(candidates.isEmpty())"" else {
            val sameFile=candidates.any { it.from[0]==m.from[0] }
            val sameRank=candidates.any { it.from[1]==m.from[1] }
            when {
                !sameFile -> m.from[0].toString()
                !sameRank -> m.from[1].toString()
                else -> m.from
            }
        }
        val origin=if(type=='P'&&capture)m.from[0].toString() else ambiguity
        val promotion=if(m.promotion!=null)"="+m.promotion.uppercaseChar() else ""
        return letter+origin+(if(capture)"x" else "")+m.to+promotion+suffix
    }
    fun uciHistory():List<String> = moveHistory.map { it.from+it.to+(it.promotion?.toString()?:"") }
    private val moveHistory=mutableListOf<ChessMove>()
    fun play(move:ChessMove):MoveResult {
        require(move in legalMoves()){"Illegal move: $move"}
        previous.add(position)
        moveHistory.add(move)
        position=apply(position,move)
        val check=inCheck()
        val hasMoves=legalMoves().isNotEmpty()
        return MoveResult(position,move,check,check&&!hasMoves,!check&&!hasMoves,if(hasMoves)automaticDrawReason() else if(!check)"Пат" else null)
    }
    fun undo():Boolean {
        if(previous.isEmpty())return false
        position=previous.removeAt(previous.lastIndex)
        moveHistory.removeAt(moveHistory.lastIndex)
        return true
    }
    fun reset(){position=BoardPosition.fromFen(BoardPosition.INITIAL_FEN);previous.clear();moveHistory.clear()}
}
