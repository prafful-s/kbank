
$(document).ready(function(){
    
  $(".cmp-navigation--burger").on("click", function(){
      	console.log("burger menu clicked");
      
      	$(this).find(".cmp-navigation__group").toggleClass("overlay");
  });
    
 
    
});